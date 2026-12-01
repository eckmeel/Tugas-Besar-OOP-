package nangorblast.powerup;

import nangorblast.common.Position;
import nangorblast.player.Player;

/** Fire Up: blastrange +1, maksimal 5 tile. */
public class FireUp extends PowerUp {

    public FireUp(Position position) {
        super(position);
    }

    @Override
    public void apply(Player p) {
        p.addBlastRange();
    }

    @Override
    public char getSymbol() {
        return PowerUpType.FIRE_UP.symbol();
    }

    @Override
    public PowerUpType getType() {
        return PowerUpType.FIRE_UP;
    }
}