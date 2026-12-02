package nangorblast.map;

import java.util.List;

import nangorblast.common.Position;

/**
 * Mekanisme lingkungan khusus suatu tipe map (F07.3), misalnya Water/Switch/
 * Gate pada Blue Resort.
 *
 * Strategy pattern: {@link GameMap} tidak berisi if-else per tipe map, tetapi
 * mendelegasikan perilaku tile khusus ke objek mekanisme. Menambah mekanisme
 * map lain cukup membuat kelas baru yang meng-implement interface ini
 * (Open/Closed Principle), GameMap tidak perlu diubah.
 *
 * Semua method default mengikuti perilaku bawaan {@link TileType}.
 */
public interface MapMechanism {

    /** Nama mekanisme untuk log dan tampilan. */
    String name();

    /** Apakah tile terrain ini bisa dilalui sekarang (belum memperhitungkan block). */
    default boolean isPassable(Position p, TileType tile) {
        return tile.isPassableByDefault();
    }

    /** Apakah tile terrain ini menghentikan penyebaran Explosion sekarang. */
    default boolean stopsExplosion(Position p, TileType tile) {
        return tile == TileType.GATE;
    }

    /** Simbol tile saat ini, misalnya 'G' atau 'g' untuk Gate. */
    default char symbolAt(Position p, TileType tile) {
        return tile.symbol();
    }

    /** Dipanggil ketika player masuk ke tile {@code p}. */
    default void onPlayerEnter(Position p, TileType tile) { }

    /** Dipanggil setiap tick dari Bomb &amp; Map Loop (F09.3). */
    default void update(double dt, TileOccupancy occupancy) { }

    /** Kembalikan mekanisme ke kondisi awal map (F00.2 poin 7, F00.4). */
    void reset();

    /** Informasi singkat kondisi mekanisme untuk HUD, boleh kosong. */
    default List<String> statusLines() {
        return List.of();
    }
}
