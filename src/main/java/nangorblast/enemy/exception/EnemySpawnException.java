package nangorblast.enemy.exception;

import nangorblast.common.Position;

/** Dilempar ketika enemy didaftarkan pada tile yang tidak valid. */
public class EnemySpawnException extends EnemyException {

    private static final long serialVersionUID = 1L;

    private final transient Position position;

    public EnemySpawnException(Position position, String reason) {
        super("Gagal spawn enemy di " + position + ": " + reason);
        this.position = position;
    }

    /** Untuk kesalahan yang tidak terkait satu posisi, misal jumlah enemy di map salah. */
    public EnemySpawnException(String reason) {
        super("Gagal spawn enemy: " + reason);
        this.position = null;
    }

    /** Posisi bermasalah, atau null jika kesalahan tidak terkait satu posisi. */
    public Position getPosition() {
        return position;
    }
}
