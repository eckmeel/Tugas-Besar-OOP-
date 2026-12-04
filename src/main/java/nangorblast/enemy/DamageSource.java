package nangorblast.enemy;

public enum DamageSource {
    NORMAL_BOMB(1),
    REMOTE_BOMB(1),
    PUMPED_BOMB(2);

    private final int bossDamage;

    DamageSource(int bossDamage) {
        this.bossDamage = bossDamage;
    }

    public int bossDamage() {
        return bossDamage;
    }
}
