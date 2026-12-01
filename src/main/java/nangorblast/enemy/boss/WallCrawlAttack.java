package nangorblast.enemy.boss;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import nangorblast.common.Position;
import nangorblast.enemy.EnemyContext;
import nangorblast.enemy.Pathfinder;

/**
 * Mantis - Wall Crawl: berpindah cepat menyusuri jalur dekat dinding arena.
 * Tidak memberi damage selama pindah (hanya kontak). Fase 2: setelah sampai,
 * Mantis langsung melakukan Scythe Swipe ke arah player.
 */
public class WallCrawlAttack implements AttackPattern {

    private static final int MIN_DISTANCE = 3;

    private final AttackPattern followUp;

    public WallCrawlAttack(AttackPattern followUp) {
        this.followUp = followUp;
    }

    @Override
    public String name() {
        return "Wall Crawl";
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
        return !candidates(boss, ctx).isEmpty();
    }

    private List<List<Position>> candidates(Boss boss, EnemyContext ctx) {
        Predicate<Position> passable = p -> ctx.isWalkable(p) && ctx.isInArena(p) && !ctx.isOccupiedByEnemy(p, boss);
        List<List<Position>> out = new ArrayList<>();
        Position from = boss.getPosition();
        for (int y = 0; y < ctx.height(); y++) {
            for (int x = 0; x < ctx.width(); x++) {
                Position p = new Position(x, y);
                boolean nearWall = x == 1 || y == 1 || x == ctx.width() - 2 || y == ctx.height() - 2;
                if (!nearWall || p.manhattan(from) < MIN_DISTANCE || p.equals(ctx.playerPosition())
                        || !passable.test(p)) {
                    continue;
                }
                List<Position> path = Pathfinder.path(from, p, ctx, passable);
                if (!path.isEmpty()) {
                    out.add(path);
                }
            }
        }
        return out;
    }

    @Override
    public AttackPlan plan(Boss boss, EnemyContext ctx) {
        List<List<Position>> options = candidates(boss, ctx);
        List<Position> path = options.get(ctx.random().nextInt(options.size()));
        return new AttackPlan(this, boss.getDirection(), path.get(path.size() - 1), Set.of())
                .withPaths(List.of(path));
    }

    @Override
    public void onActiveTick(Boss boss, EnemyContext ctx, AttackPlan plan, double progress) {
        BossMoves.follow(boss, ctx, plan.paths().get(0), progress);
    }

    @Override
    public void onFinish(Boss boss, EnemyContext ctx, AttackPlan plan) {
        if (boss.getCurrentPhase() >= 2) {
            boss.faceTowards(ctx.playerPosition());
            boss.queueAttack(followUp);
        }
    }
}
