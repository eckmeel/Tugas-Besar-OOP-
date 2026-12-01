package nangorblast.enemy.boss;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.enemy.EnemyContext;

/**
 * Leviathan - Bubble Attack: projectile bergerak horizontal/vertikal menuju
 * posisi target dan berhenti ketika mengenai Block atau mencapai target.
 * Fase 2: 2 gelembung ke 2 target berbeda.
 */
public class ProjectileAttack implements AttackPattern {

    @Override
    public String name() {
        return "Bubble Attack";
    }

    @Override
    public double duration(int phase) {
        return 0.75;
    }

    @Override
    public boolean makesVulnerable() {
        return false;
    }

    @Override
    public AttackPlan plan(Boss boss, EnemyContext ctx) {
        Position player = ctx.playerPosition();
        List<Position> targets = new ArrayList<>();
        targets.add(player);
        if (boss.getCurrentPhase() >= 2) {
            secondTarget(player, ctx).ifPresent(targets::add);
        }
        List<List<Position>> paths = new ArrayList<>();
        Set<Position> tiles = new LinkedHashSet<>();
        Position b = boss.getPosition();
        for (Position t : targets) {
            Direction d = Direction.towards(b, t, boss.getDirection());
            int len = d.isHorizontal() ? Math.abs(t.x() - b.x()) : Math.abs(t.y() - b.y());
            List<Position> path = AttackShapes.line(b, d, len, ctx);
            if (!path.isEmpty()) {
                paths.add(path);
                tiles.addAll(path);
            }
        }
        return new AttackPlan(this, boss.getDirection(), player, tiles).withPaths(paths);
    }

    private java.util.Optional<Position> secondTarget(Position player, EnemyContext ctx) {
        List<Position> options = new ArrayList<>();
        for (int dy = -3; dy <= 3; dy++) {
            for (int dx = -3; dx <= 3; dx++) {
                Position p = player.offset(dx, dy);
                if (!p.equals(player) && p.manhattan(player) <= 3 && ctx.inBounds(p) && ctx.isWalkable(p)) {
                    options.add(p);
                }
            }
        }
        if (options.isEmpty()) {
            return java.util.Optional.empty();
        }
        return java.util.Optional.of(options.get(ctx.random().nextInt(options.size())));
    }

    @Override
    public void onActivate(Boss boss, EnemyContext ctx, AttackPlan plan) {
        onActiveTick(boss, ctx, plan, 0.0);
    }

    @Override
    public void onActiveTick(Boss boss, EnemyContext ctx, AttackPlan plan, double progress) {
        Set<Position> current = new LinkedHashSet<>();
        for (List<Position> path : plan.paths()) {
            int idx = Math.min(path.size() - 1, (int) Math.floor(progress * path.size()));
            current.add(path.get(idx));
        }
        plan.setHitTiles(current);
    }
}
