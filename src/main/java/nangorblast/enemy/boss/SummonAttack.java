package nangorblast.enemy.boss;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Queue;
import java.util.Set;
import java.util.function.BooleanSupplier;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.enemy.EnemyContext;
import nangorblast.enemy.normal.Hatchling;

/**
 * Mantis - Spiderling: memanggil 3 Hatchling (fase 2: 4) pada tile kosong
 * terdekat. Serangan ini tidak memberi damage langsung.
 */
public class SummonAttack implements AttackPattern {

    private static final int MAX_DISTANCE = 3;

    private final BooleanSupplier allowed;

    /** @param allowed batas agar Hatchling tidak menumpuk tanpa batas */
    public SummonAttack(BooleanSupplier allowed) {
        this.allowed = allowed;
    }

    @Override
    public String name() {
        return "Spiderling";
    }

    @Override
    public double duration(int phase) {
        return 1.0;
    }

    @Override
    public boolean makesVulnerable() {
        return false;
    }

    @Override
    public boolean canUse(Boss boss, EnemyContext ctx) {
        return allowed.getAsBoolean();
    }

    @Override
    public AttackPlan plan(Boss boss, EnemyContext ctx) {
        int count = boss.getCurrentPhase() >= 2 ? 4 : 3;
        return new AttackPlan(this, boss.getDirection(), ctx.playerPosition(), spawnTiles(boss, ctx, count));
    }

    private Set<Position> spawnTiles(Boss boss, EnemyContext ctx, int count) {
        Set<Position> out = new LinkedHashSet<>();
        Set<Position> seen = new HashSet<>();
        Queue<Position> queue = new ArrayDeque<>();
        Position origin = boss.getPosition();
        queue.add(origin);
        seen.add(origin);
        while (!queue.isEmpty() && out.size() < count) {
            Position cur = queue.poll();
            for (Direction d : Direction.values()) {
                Position n = cur.translate(d);
                if (!seen.add(n) || !ctx.inBounds(n) || !ctx.isWalkable(n)
                        || n.manhattan(origin) > MAX_DISTANCE) {
                    continue;
                }
                queue.add(n);
                if (!n.equals(ctx.playerPosition()) && !ctx.isOccupiedByEnemy(n, null) && out.size() < count) {
                    out.add(n);
                }
            }
        }
        return out;
    }

    @Override
    public void onActivate(Boss boss, EnemyContext ctx, AttackPlan plan) {
        for (Position p : plan.warningTiles()) {
            if (ctx.isWalkable(p) && !ctx.isOccupiedByEnemy(p, null) && !p.equals(ctx.playerPosition())) {
                boss.summon(new Hatchling(p));
            }
        }
        plan.setHitTiles(Set.of());
    }
}
