package nangorblast.powerup;

import nangorblast.common.Position;
import nangorblast.player.Player;

/** Remote Detonator: bisa menggunakan Remote Bomb. */
public class RemoteDetonator extends PowerUp {

    public RemoteDetonator(Position position) {
        super(position);
    }

    @Override
    public void apply(Player p) {
        p.unlockRemote();
    }

    @Override
    public char getSymbol() {
        return PowerUpType.REMOTE_DETONATOR.symbol();
    }

    @Override
    public PowerUpType getType() {
        return PowerUpType.REMOTE_DETONATOR;
    }
}