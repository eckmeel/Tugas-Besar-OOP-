package nangorblast.core.exception;

/** Dilempar ketika pemain memasukkan pilihan menu yang tidak tersedia (F09.1.2). */
public class InvalidInputException extends GameException {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
