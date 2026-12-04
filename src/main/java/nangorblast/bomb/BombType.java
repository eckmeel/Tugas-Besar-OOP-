package nangorblast.bomb;

import nangorblast.block.BlastPower;
import nangorblast.enemy.DamageSource;

public enum BombType implements BlastPower {
    NORMAL("Normal", DamageSource.NORMAL_BOMB),
    PUMPED("Pumped", DamageSource.PUMPED_BOMB),
    REMOTE("Remote", DamageSource.REMOTE_BOMB);

    private final String label;
    private final DamageSource damageSource;

    BombType(String label, DamageSource damageSource) {
        this.label = label;
        this.damageSource = damageSource;
    }

    public String label() {
        return label;
    }

    public DamageSource damageSource() {
        return damageSource;
    }

    @Override
    public boolean breaksReinforced() {
        return this == PUMPED;
    }
}