package nangorblast.enemy.boss;

import java.util.LinkedHashSet;
import java.util.List;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.enemy.EnemyContext;

/**
 * Draco - Swoop: menerjang lurus ke posisi player saat serangan dimulai.
 * Hanya bisa dipakai jika Draco dan player sebaris/sekolom dan tidak terhalang block.
 */
public class SwoopAttack implements AttackPattern {

    @Override
    public String name() {
        return "Swoop";
    }

    @Override
    public double duration(int phase) {
        return phase >= 2 ? 0.5 : 1.0;
    }

    @Override
    public boolean makesVulnerable() {
        return true;
    }

    @Override
    public boolean canUse(Boss boss, EnemyContext ctx) {
        Position b = boss.getPosition();
        Position p = ctx.playerPosition();
        if (b.equals(p) || !b.sameRowOrColumn(p)) {
            return false;
        }
        return route(boss, ctx).size() == b.manhattan(p);
    }

    private List<Position> route(Boss boss, EnemyContext ctx) {
        Position b = boss.getPosition();
        Position p = ctx.playerPosition();
        Direction d = Direction.towards(b, p, boss.getDirection());
        return AttackShapes.line(b, d, b.manhattan(p), ctx);
    }

    @Override
    public AttackPlan plan(Boss boss, EnemyContext ctx) {
        List<Position> path = route(boss, ctx);
        return new AttackPlan(this, boss.getDirection(), ctx.playerPosition(), new LinkedHashSet<>(path))
                .withPaths(List.of(path));
    }

    @Override
    public void onActiveTick(Boss boss, EnemyContext ctx, AttackPlan plan, double progress) {
        BossMoves.follow(boss, ctx, plan.paths().get(0), progress);
    }
}
