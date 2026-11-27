package nangorblast.enemy.normal;

import java.util.List;

import nangorblast.common.Position;

/**
 * Hatchling: Normal Enemy tambahan yang dipanggil Mantis (Spiderling).
 * Selalu bergerak mendekati player (jarak deteksi tak terbatas).
 */
public class Hatchling extends ChaseEnemy {

    public Hatchling(Position spawn) {
        super(spawn, new PatrolPath(List.of(spawn)), DEFAULT_SPEED, Integer.MAX_VALUE);
    }
}
