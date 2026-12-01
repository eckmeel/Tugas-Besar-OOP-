package nangorblast.powerup;

/** Jenis Power-Up (F06.2) */
public enum PowerUpType {
    BOMB_UP('+', "Bomb Up"),
    FIRE_UP('f', "Fire Up"),
    SPEED_UP('s', "Speed Up"),
    REMOTE_DETONATOR('r', "Remote Detonator"),
    HEART('h', "Heart");

    private final char symbol;
    private final String label;

    PowerUpType(char symbol, String label) {
        this.symbol = symbol;
        this.label = label;
    }

    public char symbol() {
        return symbol;
    }

    public String label() {
        return label;
    }
}