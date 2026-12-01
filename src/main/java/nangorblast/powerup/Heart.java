package nangorblast.powerup;

import nangorblast.common.Position;
import nangorblast.player.Player;

/** Heart: nyawa +1, maksimal 5. */
public class Heart extends PowerUp {

    public Heart(Position position) {
        super(position);
    }

    @Override
    public void apply(Player p) {
        p.addLife();
    }

    @Override
    public char getSymbol() {
        return PowerUpType.HEART.symbol();
    }

    @Override
    public PowerUpType getType() {
        return PowerUpType.HEART;
    }
}