package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

/** Bomb dasar (F02.2.1)*/
public class NormalBomb extends Bomb {

    public static final double FUSE = 3.0;

    public NormalBomb(Player owner, Position position) {
        super(owner, position, owner.getBlastRange(), FUSE);
    }

    @Override
    public int getBossDamage() {
        return BombType.NORMAL.damageSource().bossDamage();
    }

    @Override
    public boolean canDestroyReinforced() {
        return false;
    }

    @Override
    public BombType getType() {
        return BombType.NORMAL;
    }
}