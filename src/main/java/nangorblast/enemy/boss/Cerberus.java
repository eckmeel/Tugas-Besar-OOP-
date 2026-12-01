package nangorblast.enemy.boss;

import java.util.List;
import java.util.Optional;

import nangorblast.common.Position;
import nangorblast.enemy.Enemy;

/**
 * F05.3.6 Boss Black Fortress - Cerberus (4 health, 250 skor).
 * Rentan setelah Missile Barrage atau Laser Sweep. Setelah kalah, Altair muncul.
 */
public class Cerberus extends Boss {

    public static final int HEALTH = 4;
    public static final int SCORE = 250;

    private final List<AttackPattern> patterns;

    public Cerberus(Position spawn) {
        super("Cerberus", spawn, HEALTH, SCORE);
        AttackPattern laserSweep = new AreaAttack("Laser Sweep", 1.0, 1.0,
                (b, c, t) -> AttackShapes.lines(t, c.random().nextBoolean(), b.getCurrentPhase() >= 2 ? 2 : 1, c))
                .vulnerableAfter();
        this.patterns = List.of(new MissileBarrageAttack(), laserSweep);
    }

    @Override
    public Optional<Enemy> nextStage() {
        return Optional.of(new Altair(getSpawnPosition()));
    }

    @Override
    protected List<AttackPattern> patternsForPhase(int phase) {
        return patterns;
    }
}
