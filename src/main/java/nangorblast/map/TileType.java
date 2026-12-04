package nangorblast.map;

import java.util.Optional;

public enum TileType {

    FLOOR('.', true, 1.0),
    EXIT('X', true, 1.0),
    WATER('W', true, 0.5),
    SWITCH('S', true, 1.0),
    GATE('G', false, 1.0);

    private final char symbol;
    private final boolean passableByDefault;
    private final double speedMultiplier;

    TileType(char symbol, boolean passableByDefault, double speedMultiplier) {
        this.symbol = symbol;
        this.passableByDefault = passableByDefault;
        this.speedMultiplier = speedMultiplier;
    }

    public static Optional<TileType> fromSymbol(char c) {
        for (TileType t : values()) {
            if (t.symbol == c) {
                return Optional.of(t);
            }
        }
        return Optional.empty();
    }

    public char symbol() {
        return symbol;
    }

    public boolean isPassableByDefault() {
        return passableByDefault;
    }

    public double speedMultiplier() {
        return speedMultiplier;
    }
}
