package nangorblast.enemy.exception;

/** Dilempar ketika jalur patrol kosong / tidak valid (unchecked: kesalahan programmer). */
public class InvalidPatrolPathException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public InvalidPatrolPathException(String message) {
        super(message);
    }
}
