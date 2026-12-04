package nangorblast.map;

public enum GateState {
    OPEN,
    CLOSING,
    CLOSED;

    public boolean isPassable() {
        return this != CLOSED;
    }

    public boolean stopsExplosion() {
        return this == CLOSED;
    }

    public char symbol() {
        return this == CLOSED ? TileType.GATE.symbol() : MapSymbols.GATE_OPEN;
    }
}
