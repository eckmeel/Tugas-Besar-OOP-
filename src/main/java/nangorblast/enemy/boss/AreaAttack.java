package nangorblast.enemy.boss;

import java.util.Set;
import java.util.function.BiPredicate;

import nangorblast.common.Position;
import nangorblast.enemy.EnemyContext;

/**
 * Serangan area statis yang cukup didefinisikan lewat "bentuk" area-nya.
 * Dipakai untuk mayoritas serangan boss (Fire Breath, Wing Gust, Tsunami, ...).
 */
public class AreaAttack implements AttackPattern {

    /** Fungsi bentuk area; {@code target} = posisi player saat Warning dimulai. */
    @FunctionalInterface
    public interface Shape {
        Set<Position> tiles(Boss boss, EnemyContext ctx, Position target);
    }

    private final String name;
    private final double durationPhase1;
    private final double durationPhase2;
    private final Shape shape;
    private boolean vulnerable;
    private BiPredicate<Boss, EnemyContext> usable = (b, c) -> true;

    public AreaAttack(String name, double durationPhase1, double durationPhase2, Shape shape) {
        this.name = name;
        this.durationPhase1 = durationPhase1;
        this.durationPhase2 = durationPhase2;
        this.shape = shape;
    }

    /** Tandai bahwa boss rentan setelah serangan ini. */
    public AreaAttack vulnerableAfter() {
        this.vulnerable = true;
        return this;
    }

    public AreaAttack usableWhen(BiPredicate<Boss, EnemyContext> condition) {
        this.usable = condition;
        return this;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public double duration(int phase) {
        return phase >= 2 ? durationPhase2 : durationPhase1;
    }

    @Override
    public boolean makesVulnerable() {
        return vulnerable;
    }

    @Override
    public boolean canUse(Boss boss, EnemyContext ctx) {
        return usable.test(boss, ctx);
    }

    @Override
    public AttackPlan plan(Boss boss, EnemyContext ctx) {
        Position target = ctx.playerPosition();
        return new AttackPlan(this, boss.getDirection(), target, shape.tiles(boss, ctx, target));
    }
}
