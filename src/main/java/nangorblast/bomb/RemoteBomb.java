package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

/**
 * Bomb yang diledakkan manual (F02.2.3)
 * hanya lewat perintah DETONATE atau saat terkena ledakan bomb lain.
 */
public class RemoteBomb extends Bomb {

    public RemoteBomb(Player owner, Position position) {
        super(owner, position, owner.getBlastRange(), 0);
    }

    /** Fuse tidak berjalan. Bomb hanya siap meledak setelah {@link #trigger()}. */
    @Override
    public boolean tick(double dt) {
        return isReadyToExplode();
    }

    @Override
    public boolean isReadyToExplode() {
        return isActive() && isTriggered();
    }

    @Override
    public int getBossDamage() {
        return BombType.REMOTE.damageSource().bossDamage();
    }

    @Override
    public boolean canDestroyReinforced() {
        return false;
    }

    @Override
    public BombType getType() {
        return BombType.REMOTE;
    }
}