package nangorblast.core.exception;

public class GameInitException extends GameException {

    private static final long serialVersionUID = 1L;

    public GameInitException(String message) {
        super(message);
    }

    public GameInitException(String message, Throwable cause) {
        super(message, cause);
    }
}
