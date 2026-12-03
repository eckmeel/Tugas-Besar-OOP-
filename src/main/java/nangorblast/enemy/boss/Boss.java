package nangorblast.enemy.boss;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.enemy.DamageSource;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.EnemyContext;

public abstract class Boss extends Enemy {

    public static final double WARNING_TIME = 1.0;
    public static final double COOLDOWN_TIME = 5.0;
    public static final double VULNERABLE_TIME = 4.0;
    public static final int DEFAULT_HEALTH = 8;
    public static final int DEFAULT_SCORE = 500;

    private static final Logger LOG = System.getLogger(Boss.class.getName());

    private final String bossName;
    private final int maxHealth;

    private volatile BossState state = BossState.COOLDOWN;
    private volatile int currentPhase = 1;
    private volatile boolean vulnerable;
    private volatile AttackPlan currentPlan;
    private AttackPattern lastPattern;
    private AttackPattern queuedPattern;
    private double stateTimer;
    private double attackCooldown = COOLDOWN_TIME;

    private final Queue<Enemy> pendingSpawns = new ConcurrentLinkedQueue<>();

    protected Boss(String bossName, Position spawn, int maxHealth, int scoreValue) {
        super(spawn, maxHealth, 1.0, scoreValue);
        this.bossName = bossName;
        this.maxHealth = maxHealth;
    }

    protected abstract List<AttackPattern> patternsForPhase(int phase);

    protected int phaseTwoThreshold() {
        return maxHealth / 2;
    }

    @Override
    public char symbol() {
        return 'B';
    }

    @Override
    protected void tick(double dt, EnemyContext ctx) {
        switch (state) {
            case IDLE -> {
                faceTowards(ctx.playerPosition());
                startNextAttack(ctx);
            }
            case WARNING -> {
                stateTimer -= dt;
                if (stateTimer <= 0) {
                    activate(ctx);
                }
            }
            case ATTACKING -> {
                AttackPlan plan = currentPlan;
                double total = plan.pattern().duration(currentPhase);
                stateTimer -= dt;
                double progress = Math.min(1.0, Math.max(0.0, 1.0 - stateTimer / total));
                plan.pattern().onActiveTick(this, ctx, plan, progress);
                applyHit(ctx, plan);
                if (stateTimer <= 0) {
                    finishAttack(ctx);
                }
            }
            case COOLDOWN -> {
                attackCooldown -= dt;
                if (vulnerable && COOLDOWN_TIME - attackCooldown >= VULNERABLE_TIME) {
                    vulnerable = false;
                }
                if (attackCooldown <= 0) {
                    attackCooldown = 0;
                    vulnerable = false;
                    state = BossState.IDLE;
                }
            }
        }
    }

    private void startNextAttack(EnemyContext ctx) {
        List<AttackPattern> candidates = new ArrayList<>();
        for (AttackPattern p : patternsForPhase(currentPhase)) {
            if (p.canUse(this, ctx)) {
                candidates.add(p);
            }
        }
        if (candidates.size() > 1) {
            candidates.remove(lastPattern);
        }
        if (candidates.isEmpty()) {
            return;
        }
        AttackPattern chosen = candidates.get(ctx.random().nextInt(candidates.size()));
        beginWarning(chosen, ctx);
    }

    private void beginWarning(AttackPattern pattern, EnemyContext ctx) {
        currentPlan = pattern.plan(this, ctx);
        state = BossState.WARNING;
        stateTimer = WARNING_TIME;
        LOG.log(Level.DEBUG, "{0} warning {1} -> {2} tile", bossName, pattern.name(),
                currentPlan.warningTiles().size());
    }

    private void activate(EnemyContext ctx) {
        AttackPlan plan = currentPlan;
        state = BossState.ATTACKING;
        stateTimer = plan.pattern().duration(currentPhase);
        plan.pattern().onActivate(this, ctx, plan);
        applyHit(ctx, plan);
    }

    private void applyHit(EnemyContext ctx, AttackPlan plan) {
        if (!plan.isPlayerHit() && ctx.damagePlayersAt(plan.hitTiles(), bossName + ":" + plan.pattern().name())) {
            plan.markPlayerHit();
        }
    }

    private void finishAttack(EnemyContext ctx) {
        AttackPlan plan = currentPlan;
        plan.pattern().onFinish(this, ctx, plan);
        lastPattern = plan.pattern();
        if (queuedPattern != null) {
            AttackPattern next = queuedPattern;
            queuedPattern = null;
            beginWarning(next, ctx);
            return;
        }
        vulnerable = plan.pattern().makesVulnerable();
        currentPlan = null;
        state = BossState.COOLDOWN;
        attackCooldown = COOLDOWN_TIME;
        LOG.log(Level.DEBUG, "{0} cooldown, vulnerable={1}", bossName, vulnerable);
    }

    protected void queueAttack(AttackPattern pattern) {
        this.queuedPattern = pattern;
    }


    @Override
    protected boolean canBeDamaged() {
        return vulnerable;
    }

    @Override
    protected int damageFrom(DamageSource source) {
        return source.bossDamage();
    }

    @Override
    protected void onDamaged() {
        if (currentPhase == 1 && health <= phaseTwoThreshold()) {
            currentPhase = 2;
            LOG.log(Level.DEBUG, "{0} memasuki fase 2", bossName);
        }
    }

    void faceTowards(Position target) {
        direction = Direction.towards(position, target, direction);
    }

    boolean tryMoveTo(Position p, EnemyContext ctx) {
        if (p.equals(position)) {
            return true;
        }
        if (ctx.isWalkable(p) && ctx.isInArena(p) && !ctx.isOccupiedByEnemy(p, this)) {
            direction = Direction.towards(position, p, direction);
            position = p;
            return true;
        }
        return false;
    }

    protected void summon(Enemy minion) {
        pendingSpawns.add(minion);
    }

    public List<Enemy> drainSpawns() {
        List<Enemy> out = new ArrayList<>();
        Enemy e;
        while ((e = pendingSpawns.poll()) != null) {
            out.add(e);
        }
        return out;
    }

    @Override
    protected void onReset() {
        state = BossState.COOLDOWN;
        currentPhase = 1;
        vulnerable = false;
        currentPlan = null;
        lastPattern = null;
        queuedPattern = null;
        stateTimer = 0;
        attackCooldown = COOLDOWN_TIME;
        pendingSpawns.clear();
    }

    public Set<Position> warningTiles() {
        AttackPlan p = currentPlan;
        return state == BossState.WARNING && p != null ? p.warningTiles() : Set.of();
    }

    public Set<Position> attackTiles() {
        AttackPlan p = currentPlan;
        return state == BossState.ATTACKING && p != null ? p.hitTiles() : Set.of();
    }

    public String getBossName() { return bossName; }

    public int getMaxHealth() { return maxHealth; }

    public int getCurrentPhase() { return currentPhase; }

    public BossState getState() { return state; }

    public boolean isVulnerable() { return vulnerable; }

    public double getAttackCooldown() { return attackCooldown; }

    public AttackPattern getAttackPattern() {
        AttackPlan p = currentPlan;
        return p == null ? null : p.pattern();
    }

    public AttackPattern getLastPattern() { return lastPattern; }

    @Override
    public String toString() {
        return bossName + "@" + position + "[hp=" + health + "/" + maxHealth
                + ",phase=" + currentPhase + "," + state + (vulnerable ? ",VULNERABLE" : "") + "]";
    }
}
