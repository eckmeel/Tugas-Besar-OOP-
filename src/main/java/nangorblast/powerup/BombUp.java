package nangorblast.powerup;

import nangorblast.common.Position;
import nangorblast.player.Player;

/** Bomb Up: kapasitas bomb +1, maksimal 3. */
public class BombUp extends PowerUp {

    public BombUp(Position position) {
        super(position);
    }

    @Override
    public void apply(Player p) {
        p.addBombCapacity();
    }

    @Override
    public char getSymbol() {
        return PowerUpType.BOMB_UP.symbol();
    }

    @Override
    public PowerUpType getType() {
        return PowerUpType.BOMB_UP;
    }
}