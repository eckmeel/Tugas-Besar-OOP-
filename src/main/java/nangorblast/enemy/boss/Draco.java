package nangorblast.enemy.boss;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import nangorblast.common.Position;
import nangorblast.enemy.EnemyContext;

/** F05.3.2 Boss Green Garden - Draco. Rentan setelah Fire Breath dan Swoop. */
public class Draco extends Boss {

    private final List<AttackPattern> patterns;

    public Draco(Position spawn) {
        super("Draco", spawn, DEFAULT_HEALTH, DEFAULT_SCORE);
        AttackPattern fireBreath = new AreaAttack("Fire Breath", 1.0, 0.5,
                (b, c, t) -> new LinkedHashSet<>(
                        AttackShapes.line(b.getPosition(), b.getDirection(), AttackShapes.UNLIMITED, c)))
                .vulnerableAfter();
        AttackPattern bite = new AreaAttack("Bite", 0.75, 0.75, (b, c, t) -> biteTiles(b, c))
                .usableWhen((b, c) -> biteTiles(b, c).contains(c.playerPosition()));
        AttackPattern wingGust = new AreaAttack("Wing Gust", 1.0, 1.0,
                (b, c, t) -> AttackShapes.around(b.getPosition(), b.getCurrentPhase() >= 2 ? 2 : 1, c));
        this.patterns = List.of(fireBreath, bite, new SwoopAttack(), wingGust);
    }

    private static Set<Position> biteTiles(Boss b, EnemyContext c) {
        int reach = b.getCurrentPhase() >= 2 ? 2 : 1;
        return new LinkedHashSet<>(AttackShapes.line(b.getPosition(), b.getDirection(), reach, c));
    }

    @Override
    protected List<AttackPattern> patternsForPhase(int phase) {
        return patterns;
    }
}
