package nangorblast.map.exception;

public class MapLoadException extends MapException {

    private static final long serialVersionUID = 1L;

    public MapLoadException(String message) {
        super(message);
    }

    public MapLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
