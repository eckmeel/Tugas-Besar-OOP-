package nangorblast.enemy;

/**
 * Sumber damage ke enemy. Fitur Bomb/Explosion (F02/F03) tinggal memetakan
 * BombType miliknya ke enum ini saat memanggil
 * {@link EnemyController#damageAt(java.util.Collection, DamageSource)}.
 */
public enum DamageSource {
    NORMAL_BOMB(1),
    REMOTE_BOMB(1),
    PUMPED_BOMB(2);

    private final int bossDamage;

    DamageSource(int bossDamage) {
        this.bossDamage = bossDamage;
    }

    /** Damage ke boss yang sedang rentan (Normal/Remote 1, Pumped 2). */
    public int bossDamage() {
        return bossDamage;
    }
}
