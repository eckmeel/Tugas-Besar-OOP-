package nangorblast.map.exception;

import nangorblast.core.exception.GameException;

public class MapException extends GameException {

    private static final long serialVersionUID = 1L;

    public MapException(String message) {
        super(message);
    }

    public MapException(String message, Throwable cause) {
        super(message, cause);
    }
}
