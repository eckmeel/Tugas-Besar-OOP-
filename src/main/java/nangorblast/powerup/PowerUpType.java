package nangorblast.powerup;

import java.util.Optional;

import nangorblast.block.HiddenItem;

/** Jenis Power-Up (F06.2) */
public enum PowerUpType implements HiddenItem {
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

    @Override
    public char symbol() {
        return symbol;
    }

    public String label() {
        return label;
    }

    public static Optional<PowerUpType> fromSymbol(char symbol) {
        for (PowerUpType t : values()) {
            if (t.symbol == symbol) {
                return Optional.of(t);
            }
        }
        return Optional.empty();
    }
}