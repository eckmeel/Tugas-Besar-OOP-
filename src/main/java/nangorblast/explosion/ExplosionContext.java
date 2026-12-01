package nangorblast.explosion;

import java.util.Collection;

import nangorblast.common.Position;
import nangorblast.enemy.DamageSource;

/**
 * Hal-hal di luar modul Bomb/Explosion yang dibutuhkan saat ledakan terjadi:
 * isi map, enemy, dan player. Di-implement oleh kelas integrasi
 */

public interface ExplosionContext {

    /** Pengaruh sebuah tile terhadap penyebaran explosion (F03, F04, F07). */
    enum TileBlast {
        /** Tile kosong, Water, Ice, Gate OPEN, atau tile berisi bomb/entitas: explosion lewat. */
        PASS,
        /** Indestructible Block, Gate CLOSED, atau luar map: explosion berhenti, tile tidak terkena. */
        STOP,
        /** Destructible Block: block hancur, explosion berhenti di sini. */
        DESTRUCTIBLE,
        /** Reinforced Block: hanya hancur oleh bomb yang bisa menghancurkannya, explosion berhenti. */
        REINFORCED
    }

    /** Pengaruh tile {@code p} terhadap explosion. */
    TileBlast blastAt(Position p);

    void destroyBlock(Position p);

    void damageEnemies(Collection<Position> area, DamageSource source);

    /**
     * @return true jika player benar-benar kehilangan nyawa
     */
    boolean damagePlayerIfInside(Collection<Position> area, String source);
}