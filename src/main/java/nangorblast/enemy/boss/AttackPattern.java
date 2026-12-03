package nangorblast.enemy.boss;

import nangorblast.enemy.EnemyContext;

public interface AttackPattern {

    String name();
    double duration(int phase);
    boolean makesVulnerable();
    default boolean canUse(Boss boss, EnemyContext ctx) {
        return true;
    }

    AttackPlan plan(Boss boss, EnemyContext ctx);

    default void onActivate(Boss boss, EnemyContext ctx, AttackPlan plan) { }

    default void onActiveTick(Boss boss, EnemyContext ctx, AttackPlan plan, double progress) { }

    default void onFinish(Boss boss, EnemyContext ctx, AttackPlan plan) { }
}
