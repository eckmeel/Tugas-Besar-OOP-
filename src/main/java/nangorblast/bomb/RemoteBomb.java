package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

public class RemoteBomb extends Bomb {

    public RemoteBomb(Player owner, Position position) {
        super(owner, position, owner.getBlastRange(), 0);
    }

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