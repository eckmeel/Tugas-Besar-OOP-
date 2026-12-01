package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

public final class BombFactory {

    private BombFactory() { }

    public static Bomb create(BombType type, Player owner, Position pos) {
        return switch (type) {
            case NORMAL -> new NormalBomb(owner, pos);
            case PUMPED -> new PumpedBomb(owner, pos);
            case REMOTE -> new RemoteBomb(owner, pos);
        };
    }
}