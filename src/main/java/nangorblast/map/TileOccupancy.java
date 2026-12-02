package nangorblast.map;

import nangorblast.common.Position;

/**
 * Pertanyaan "apakah tile ini sedang ditempati entitas?" (player, enemy, atau
 * bomb). Dipakai Gate agar tidak menutup selama tile-nya belum kosong
 * (Aturan Umum Gate poin 5).
 *
 * Map tidak menyimpan posisi player/enemy/bomb, jadi informasi ini disediakan
 * oleh kelas GameWorld hasil integrasi, misalnya:
 * <pre>
 *   map.update(dt, p -&gt; p.equals(player.getPosition())
 *           || enemyController.enemyAt(p).isPresent()
 *           || bombs.isBombAt(p));
 * </pre>
 */
@FunctionalInterface
public interface TileOccupancy {

    /** Tidak ada entitas di mana pun (untuk test atau map tanpa Gate). */
    TileOccupancy NONE = p -> false;

    boolean isOccupied(Position p);
}
