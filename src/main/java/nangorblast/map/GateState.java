package nangorblast.map;

/**
 * Kondisi satu Gate (Aturan Umum Gate F07.3).
 *
 * {@link #CLOSING} adalah Gate yang sudah diperintah menutup tetapi tile-nya
 * masih ditempati, jadi untuk sementara tetap berperilaku seperti OPEN
 * (bisa dilewati, tidak menahan Explosion) sampai tile kosong.
 */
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

    /** 'G' untuk CLOSED, 'g' untuk OPEN dan CLOSING. */
    public char symbol() {
        return this == CLOSED ? TileType.GATE.symbol() : MapSymbols.GATE_OPEN;
    }
}
