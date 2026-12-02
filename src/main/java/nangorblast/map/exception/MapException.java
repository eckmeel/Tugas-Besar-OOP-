package nangorblast.map.exception;

import nangorblast.core.exception.GameException;

/**
 * Induk exception modul Map (F07, F00.3). Turunan dari {@link GameException}
 * milik Core supaya bisa ditangani bersama exception permainan lain.
 */
public class MapException extends GameException {

    private static final long serialVersionUID = 1L;

    public MapException(String message) {
        super(message);
    }

    public MapException(String message, Throwable cause) {
        super(message, cause);
    }
}
