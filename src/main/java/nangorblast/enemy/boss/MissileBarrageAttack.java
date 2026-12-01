package nangorblast.enemy.boss;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import nangorblast.common.Position;
import nangorblast.enemy.EnemyContext;

/**
 * Cerberus - Missile Barrage: 3 misil (fase 2: 5) ke tile kosong berbeda;
 * salah satunya posisi player saat Warning dimulai, sisanya acak.
 */
public class MissileBarrageAttack implements AttackPattern {

    @Override
    public String name() {
        return "Missile Barrage";
    }

    @Override
    public double duration(int phase) {
        return 1.0;
    }

    @Override
    public boolean makesVulnerable() {
        return true;
    }

    @Override
    public AttackPlan plan(Boss boss, EnemyContext ctx) {
        int count = boss.getCurrentPhase() >= 2 ? 5 : 3;
        Position player = ctx.playerPosition();
        Set<Position> targets = new LinkedHashSet<>();
        targets.add(player);

        List<Position> empty = new ArrayList<>();
        for (int y = 0; y < ctx.height(); y++) {
            for (int x = 0; x < ctx.width(); x++) {
                Position p = new Position(x, y);
                if (!p.equals(player) && ctx.isWalkable(p) && ctx.isInArena(p)
                        && !ctx.isOccupiedByEnemy(p, null)) {
                    empty.add(p);
                }
            }
        }
        Collections.shuffle(empty, ctx.random());
        for (int i = 0; i < empty.size() && targets.size() < count; i++) {
            targets.add(empty.get(i));
        }
        return new AttackPlan(this, boss.getDirection(), player, targets);
    }
}
