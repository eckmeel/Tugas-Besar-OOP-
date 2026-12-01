package nangorblast.enemy.boss;

import java.util.List;

import nangorblast.common.Position;

/**
 * F05.3.6 Boss Black Fortress - Altair (4 health, 250 skor, fase 2 saat health 2).
 * Fase 1: Vega Beam. Fase 2: X-Beam menggantikan Vega Beam.
 */
public class Altair extends Boss {

    public static final int HEALTH = 4;
    public static final int SCORE = 250;

    private final List<AttackPattern> phase1;
    private final List<AttackPattern> phase2;

    public Altair(Position spawn) {
        super("Altair", spawn, HEALTH, SCORE);
        AttackPattern vegaBeam = new AreaAttack("Vega Beam", 1.0, 1.0,
                (b, c, t) -> AttackShapes.lines(t, c.random().nextBoolean(), 1, c))
                .vulnerableAfter();
        AttackPattern xBeam = new AreaAttack("X-Beam", 1.5, 1.5,
                (b, c, t) -> AttackShapes.plus(t, c))
                .vulnerableAfter();
        this.phase1 = List.of(vegaBeam);
        this.phase2 = List.of(xBeam);
    }

    @Override
    protected List<AttackPattern> patternsForPhase(int phase) {
        return phase >= 2 ? phase2 : phase1;
    }
}
