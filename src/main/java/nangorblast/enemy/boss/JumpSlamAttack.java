package nangorblast.enemy.boss;

import java.util.List;

import nangorblast.common.Position;
import nangorblast.enemy.EnemyContext;

/**
 * Mantis - Jump Slam: melompat ke posisi player (saat Warning dimulai) lalu
 * menghantam area 3x3 (fase 2: 5x5) berpusat di titik pendaratan.
 */
public class JumpSlamAttack implements AttackPattern {

    @Override
    public String name() {
        return "Jump Slam";
    }

    @Override
    public double duration(int phase) {
        return 1.0;
    }

    @Override
    public boolean makesVulnerable() {
        return true;
    }

    @Override
    public AttackPlan plan(Boss boss, EnemyContext ctx) {
        Position target = ctx.playerPosition();
        boolean canLand = ctx.isWalkable(target) && ctx.isInArena(target)
                && !ctx.isOccupiedByEnemy(target, boss);
        Position landing = canLand ? target : boss.getPosition();
        int radius = boss.getCurrentPhase() >= 2 ? 2 : 1;
        return new AttackPlan(this, boss.getDirection(), target, AttackShapes.square(landing, radius, ctx))
                .withPaths(List.of(List.of(landing)));
    }

    @Override
    public void onActivate(Boss boss, EnemyContext ctx, AttackPlan plan) {
        boss.tryMoveTo(plan.paths().get(0).get(0), ctx);
    }
}
