package nangorblast.enemy.boss;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.enemy.EnemyContext;

/** F05.3.4 Boss Red Mountain - Hades. Rentan setelah Heavy Punch dan Spin Attack. */
public class Hades extends Boss {

    private final List<AttackPattern> patterns;

    public Hades(Position spawn) {
        super("Hades", spawn, DEFAULT_HEALTH, DEFAULT_SCORE);
        AttackPattern heavyPunch = new AreaAttack("Heavy Punch", 1.0, 1.0, (b, c, t) -> heavyPunch(b, c))
                .vulnerableAfter();
        AttackPattern spin = new AreaAttack("Spin Attack", 1.0, 1.0,
                (b, c, t) -> AttackShapes.around(b.getPosition(), b.getCurrentPhase() >= 2 ? 2 : 1, c))
                .vulnerableAfter();
        AttackPattern beam = new AreaAttack("Beam Attack", 1.0, 1.0,
                (b, c, t) -> AttackShapes.lines(t, c.random().nextBoolean(), b.getCurrentPhase() >= 2 ? 2 : 1, c));
        AttackPattern groundSlam = new AreaAttack("Ground Slam", 1.5, 1.5,
                (b, c, t) -> AttackShapes.front(b.getPosition(), b.getDirection(),
                        b.getCurrentPhase() >= 2 ? 4 : 3, 1, c));
        this.patterns = List.of(heavyPunch, spin, beam, groundSlam);
    }

    /** 3 tile lurus; fase 2 ditambah 2 tile di samping ujung (bentuk T). */
    private static Set<Position> heavyPunch(Boss b, EnemyContext c) {
        List<Position> line = AttackShapes.line(b.getPosition(), b.getDirection(), 3, c);
        Set<Position> out = new LinkedHashSet<>(line);
        if (b.getCurrentPhase() >= 2 && !line.isEmpty()) {
            Position tip = line.get(line.size() - 1);
            Direction side = b.getDirection().clockwise();
            for (Position p : List.of(tip.translate(side), tip.translate(side.opposite()))) {
                if (AttackShapes.open(p, c)) {
                    out.add(p);
                }
            }
        }
        return out;
    }

    @Override
    protected List<AttackPattern> patternsForPhase(int phase) {
        return patterns;
    }
}
