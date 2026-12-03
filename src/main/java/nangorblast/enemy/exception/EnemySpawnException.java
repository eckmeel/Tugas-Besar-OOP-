package nangorblast.enemy.exception;

import nangorblast.common.Position;

public class EnemySpawnException extends EnemyException {

    private static final long serialVersionUID = 1L;

    private final transient Position position;

    public EnemySpawnException(Position position, String reason) {
        super("Gagal spawn enemy di " + position + ": " + reason);
        this.position = position;
    }

    public EnemySpawnException(String reason) {
        super("Gagal spawn enemy: " + reason);
        this.position = null;
    }

    public Position getPosition() {
        return position;
    }
}
