package nangorblast.enemy.boss;

import nangorblast.enemy.EnemyContext;

/**
 * Pola serangan boss (Strategy pattern). Setiap serangan menentukan area,
 * durasi, dan apakah boss menjadi rentan setelahnya.
 *
 * Alur yang dijalankan {@link Boss}:
 * plan() saat Warning dimulai -> 1 detik Warning -> onActivate() ->
 * onActiveTick() selama durasi -> onFinish() -> cooldown 5 detik.
 */
public interface AttackPattern {

    String name();

    /** Durasi serangan aktif (detik) pada fase tertentu (1 atau 2). */
    double duration(int phase);

    /** Boss rentan 4 detik pertama cooldown setelah serangan ini selesai. */
    boolean makesVulnerable();

    /** Apakah serangan bisa dipakai pada kondisi sekarang (jangkauan, dsb.). */
    default boolean canUse(Boss boss, EnemyContext ctx) {
        return true;
    }

    /** Tentukan arah, target, dan tile serangan. Dipanggil saat Warning dimulai. */
    AttackPlan plan(Boss boss, EnemyContext ctx);

    default void onActivate(Boss boss, EnemyContext ctx, AttackPlan plan) { }

    /** @param progress 0.0 - 1.0 sepanjang durasi serangan */
    default void onActiveTick(Boss boss, EnemyContext ctx, AttackPlan plan, double progress) { }

    default void onFinish(Boss boss, EnemyContext ctx, AttackPlan plan) { }
}
