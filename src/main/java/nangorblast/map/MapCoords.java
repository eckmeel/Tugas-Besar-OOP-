package nangorblast.map;

import nangorblast.common.Position;

/**
 * Format posisi untuk pesan ke pemain. {@link Position} 0-based, sedangkan
 * layout di spesifikasi memakai kolom/baris mulai dari 1.
 */
public final class MapCoords {

    private MapCoords() { }

    /** Contoh: Position(11, 6) menjadi "kolom 12 baris 7". */
    public static String describe(Position p) {
        return "kolom " + (p.x() + 1) + " baris " + (p.y() + 1);
    }
}
