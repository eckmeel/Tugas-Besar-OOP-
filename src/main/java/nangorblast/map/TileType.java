package nangorblast.map;

import java.util.Optional;

/**
 * Jenis lantai (terrain) di bawah block dan entitas.
 *
 * Block ('#', 'D', 'R') bukan TileType; block berdiri di atas {@link #FLOOR}
 * dan setelah hancur tile-nya menjadi lantai biasa. Perilaku default di sini
 * bisa diubah oleh {@link MapMechanism}, misalnya Gate yang dibuka Switch.
 */
public enum TileType {

    /** '.' Walkable Space. */
    FLOOR('.', true, 1.0),
    /** 'X' pintu keluar, bisa dilalui. */
    EXIT('X', true, 1.0),
    /** 'W' Water Tile: bisa dilalui, kecepatan player turun 50% (Blue Resort). */
    WATER('W', true, 0.5),
    /** 'S' Switch: mengubah kondisi seluruh Gate saat player memasukinya (Blue Resort). */
    SWITCH('S', true, 1.0),
    /** 'G' Gate: default CLOSED; kondisi sebenarnya diatur mekanisme map. */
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

    /** Bisa dilalui tanpa pengaruh mekanisme (Gate dianggap CLOSED). */
    public boolean isPassableByDefault() {
        return passableByDefault;
    }

    /** Pengali kecepatan player saat berdiri di tile ini (1.0 = normal). */
    public double speedMultiplier() {
        return speedMultiplier;
    }
}
