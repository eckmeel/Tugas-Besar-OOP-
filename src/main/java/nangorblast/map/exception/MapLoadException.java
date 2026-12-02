package nangorblast.map.exception;

/** File layout map tidak ditemukan atau tidak bisa dibaca. */
public class MapLoadException extends MapException {

    private static final long serialVersionUID = 1L;

    public MapLoadException(String message) {
        super(message);
    }

    public MapLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
