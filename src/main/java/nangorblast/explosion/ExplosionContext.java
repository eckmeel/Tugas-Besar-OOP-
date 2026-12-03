package nangorblast.explosion;

import java.util.Collection;
import java.util.Set;

import nangorblast.block.BlastOutcome;
import nangorblast.block.BlastPower;
import nangorblast.common.Position;
import nangorblast.enemy.DamageSource;
import nangorblast.enemy.Enemy;
import nangorblast.player.Player;

public interface ExplosionContext {

    BlastOutcome blastAt(Position p, BlastPower power);

    void damageEnemies(Collection<Position> area, DamageSource source, Set<Enemy> alreadyHit);

    boolean damagePlayers(Collection<Position> area, String source, Set<Player> alreadyHit);
}