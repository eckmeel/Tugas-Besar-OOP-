package nangorblast.enemy;

import java.util.Collection;
import java.util.Random;

import nangorblast.common.Position;

/**
 * Kontrak "dunia" yang dibutuhkan Enemy. Enemy TIDAK bergantung langsung ke
 * kelas Map / Player / Bomb milik fitur lain, cukup ke interface ini
 * (Dependency Inversion Principle). Saat integrasi, kelas Game/Map milik
 * F00/F07 tinggal meng-implement interface ini.
 *
 * Catatan thread-safety: method di sini dipanggil dari thread "enemy-loop".
 * Implementasinya harus thread-safe dan JANGAN memanggil balik method Enemy
 * sambil memegang lock milik sendiri (hindari deadlock).
 */
public interface EnemyContext {

    int width();

    int height();

    default boolean inBounds(Position p) {
        return p.x() >= 0 && p.y() >= 0 && p.x() < width() && p.y() < height();
    }

    /**
     * Tile bisa dilalui enemy: di dalam map, bukan Block (apa pun jenisnya),
     * bukan Gate CLOSED, dan tidak ditempati bomb aktif.
     */
    boolean isWalkable(Position p);

    /**
     * Tile menghentikan serangan boss (garis lurus / projectile):
     * Block apa pun atau Gate CLOSED. Tile di luar map dianggap solid.
     */
    boolean isSolid(Position p);

    /** Batas area pertarungan boss. Default: seluruh map. */
    default boolean isInArena(Position p) {
        return inBounds(p);
    }

    /** Posisi player saat ini (pada mode 2 pemain: player aktif pertama). */
    Position playerPosition();

    /**
     * Posisi player aktif terdekat dari {@code from}, dipakai enemy yang
     * mengejar. Default: satu-satunya player (B04 meng-override).
     */
    default Position nearestPlayer(Position from) {
        return playerPosition();
    }

    /**
     * Beri damage ke setiap player aktif yang berada di salah satu tile.
     * Player yang invulnerable tetap dianggap "terkena" tetapi nyawanya tidak
     * berkurang (diurus F01).
     *
     * @return true jika ada player di salah satu tile tersebut
     */
    default boolean damagePlayersAt(Collection<Position> tiles, String source) {
        if (tiles.contains(playerPosition())) {
            damagePlayer(source);
            return true;
        }
        return false;
    }

    /**
     * Minta player kehilangan 1 nyawa. Player yang sedang invulnerable
     * harus mengabaikan panggilan ini (diurus F01).
     *
     * @param source nama sumber damage, untuk logging
     */
    void damagePlayer(String source);

    /** Apakah tile ditempati enemy aktif lain selain {@code except}. */
    boolean isOccupiedByEnemy(Position p, Enemy except);

    /** Sumber random bersama (bisa di-seed untuk testing). */
    Random random();
}
