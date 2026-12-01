package nangorblast.enemy.boss;

import java.util.LinkedHashSet;
import java.util.List;

import nangorblast.common.Position;

/** F05.3.3 Boss Blue Resort - Leviathan. Rentan setelah Tail Splash dan Tsunami. */
public class Leviathan extends Boss {

    private final List<AttackPattern> patterns;

    public Leviathan(Position spawn) {
        super("Leviathan", spawn, DEFAULT_HEALTH, DEFAULT_SCORE);
        AttackPattern tailSplash = new AreaAttack("Tail Splash", 1.0, 0.5,
                (b, c, t) -> AttackShapes.around(b.getPosition(), 1, c))
                .vulnerableAfter();
        AttackPattern anglerSmash = new AreaAttack("Angler Smash", 1.0, 1.0,
                (b, c, t) -> new LinkedHashSet<>(AttackShapes.line(b.getPosition(), b.getDirection(),
                        b.getCurrentPhase() >= 2 ? 4 : 3, c)));
        AttackPattern tsunami = new AreaAttack("Tsunami", 1.5, 1.5,
                (b, c, t) -> AttackShapes.lines(t, c.random().nextBoolean(), b.getCurrentPhase() >= 2 ? 2 : 1, c))
                .vulnerableAfter();
        this.patterns = List.of(tailSplash, anglerSmash, new ProjectileAttack(), tsunami);
    }

    @Override
    protected List<AttackPattern> patternsForPhase(int phase) {
        return patterns;
    }
}
