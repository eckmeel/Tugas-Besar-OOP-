package nangorblast.powerup;

import nangorblast.common.Position;
import nangorblast.player.Player;

public class SpeedUp extends PowerUp {

    public SpeedUp(Position position) {
        super(position);
    }

    @Override
    public void apply(Player p) {
        p.addSpeed();
    }

    @Override
    public char getSymbol() {
        return PowerUpType.SPEED_UP.symbol();
    }

    @Override
    public PowerUpType getType() {
        return PowerUpType.SPEED_UP;
    }
}