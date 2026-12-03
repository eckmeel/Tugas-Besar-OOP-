package nangorblast.enemy.exception;

public class InvalidPatrolPathException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public InvalidPatrolPathException(String message) {
        super(message);
    }
}
