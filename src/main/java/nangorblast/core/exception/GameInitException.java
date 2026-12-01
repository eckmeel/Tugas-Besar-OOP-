package nangorblast.core.exception;

/**
 * Dilempar ketika permainan gagal diinisialisasi (F00.2), misalnya karena map
 * tidak valid (F00.3). Pesan exception ini ditampilkan ke pemain dan
 * permainan tidak dimulai.
 */
public class GameInitException extends GameException {

    private static final long serialVersionUID = 1L;

    public GameInitException(String message) {
        super(message);
    }

    public GameInitException(String message, Throwable cause) {
        super(message, cause);
    }
}
