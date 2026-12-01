package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

/**
 * PumpedBomb (F02.2.2): 
 * meledak 4,5 detik setelah dipasang,
 * jangkauan 2 tile lebih jauh dari Normal Bomb (maksimal 7), dan dapat
 * menghancurkan Reinforced Block.
 */
public class PumpedBomb extends Bomb {

    public static final double FUSE = 4.5;
    public static final int RANGE_BONUS = 2;
    public static final int MAX_RANGE = 7;

    public PumpedBomb(Player owner, Position position) {
        super(owner, position, Math.min(owner.getBlastRange() + RANGE_BONUS, MAX_RANGE), FUSE);
    }

    @Override
    public int getBossDamage() {
        return BombType.PUMPED.damageSource().bossDamage();
    }

    @Override
    public boolean canDestroyReinforced() {
        return true;
    }

    @Override
    public BombType getType() {
        return BombType.PUMPED;
    }
}