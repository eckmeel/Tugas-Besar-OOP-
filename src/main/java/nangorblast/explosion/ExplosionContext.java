package nangorblast.explosion;

import java.util.Collection;
import java.util.Set;

import nangorblast.block.BlastOutcome;
import nangorblast.block.BlastPower;
import nangorblast.common.Position;
import nangorblast.enemy.DamageSource;
import nangorblast.enemy.Enemy;

/**
 * Hal-hal di luar modul Bomb/Explosion yang dibutuhkan saat ledakan terjadi:
 * isi map, enemy, dan player. Di-implement oleh kelas integrasi
 */
public interface ExplosionContext {

    BlastOutcome blastAt(Position p, BlastPower power);

    void damageEnemies(Collection<Position> area, DamageSource source, Set<Enemy> alreadyHit);

    /**
     * @return true jika player benar-benar kehilangan nyawa
     */
    boolean damagePlayerIfInside(Collection<Position> area, String source);
}