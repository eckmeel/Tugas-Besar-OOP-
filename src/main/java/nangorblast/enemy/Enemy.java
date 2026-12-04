package nangorblast.enemy;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import nangorblast.common.Direction;
import nangorblast.common.Position;

public abstract class Enemy {

    private static final AtomicInteger SEQ = new AtomicInteger();

    private final String id;
    private final Position spawnPosition;
    private final int initialHealth;
    private final double initialSpeed;
    private final int scoreValue;

    protected volatile Position position;
    protected volatile Direction direction = Direction.DOWN;
    protected volatile int health;
    protected volatile double speed;
    protected volatile boolean active = true;

    private double moveProgress;

    protected Enemy(Position spawn, int health, double speed, int scoreValue) {
        this.id = getClass().getSimpleName() + "#" + SEQ.incrementAndGet();
        this.spawnPosition = spawn;
        this.position = spawn;
        this.initialHealth = health;
        this.health = health;
        this.initialSpeed = speed;
        this.speed = speed;
        this.scoreValue = scoreValue;
    }

    public final synchronized void update(double dt, EnemyContext ctx) {
        if (!active) {
            return;
        }
        tick(dt, ctx);
        if (active) {
            ctx.damagePlayersAt(List.of(position), id + ":contact");
        }
    }

    protected abstract void tick(double dt, EnemyContext ctx);

    public abstract char symbol();

    public synchronized boolean takeDamage(DamageSource source) {
        if (!active || !canBeDamaged()) {
            return false;
        }
        health = Math.max(0, health - damageFrom(source));
        if (health == 0) {
            active = false;
            onDefeated();
        } else {
            onDamaged();
        }
        return true;
    }

    protected boolean canBeDamaged() {
        return true;
    }

    protected int damageFrom(DamageSource source) {
        return 1;
    }

    protected void onDamaged() { }

    protected void onDefeated() { }

    public Optional<Enemy> nextStage() {
        return Optional.empty();
    }

    public final synchronized void reset() {
        position = spawnPosition;
        health = initialHealth;
        speed = initialSpeed;
        direction = Direction.DOWN;
        active = true;
        moveProgress = 0;
        onReset();
    }

    protected void onReset() { }

    protected int consumeSteps(double dt) {
        moveProgress += dt * speed;
        int steps = (int) moveProgress;
        moveProgress -= steps;
        return steps;
    }

    protected boolean tryMove(Direction d, EnemyContext ctx) {
        direction = d;
        Position target = position.translate(d);
        if (ctx.isWalkable(target) && !ctx.isOccupiedByEnemy(target, this)) {
            position = target;
            return true;
        }
        return false;
    }


    public String getId() { return id; }

    public Position getPosition() { return position; }

    public Position getSpawnPosition() { return spawnPosition; }

    public Direction getDirection() { return direction; }

    public int getHealth() { return health; }

    public double getSpeed() { return speed; }

    public int getScoreValue() { return scoreValue; }

    public boolean isActive() { return active; }

    @Override
    public String toString() {
        return id + "@" + position + "[hp=" + health + (active ? "" : ",dead") + "]";
    }
}
