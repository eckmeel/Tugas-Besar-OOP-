package nangorblast.enemy.boss;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import nangorblast.common.Position;
import nangorblast.enemy.Enemy;

/** F05.3.5 Boss White Glacier - Mantis. Rentan setelah Scythe Swipe atau Jump Slam. */
public class Mantis extends Boss {

    /** Batas Hatchling aktif sekaligus agar map tidak penuh. */
    public static final int MAX_ACTIVE_HATCHLINGS = 6;

    private final List<Enemy> minions = new CopyOnWriteArrayList<>();
    private final List<AttackPattern> patterns;

    public Mantis(Position spawn) {
        super("Mantis", spawn, DEFAULT_HEALTH, DEFAULT_SCORE);
        AttackPattern scythe = new AreaAttack("Scythe Swipe", 1.0, 1.0,
                (b, c, t) -> AttackShapes.front(b.getPosition(), b.getDirection(),
                        b.getCurrentPhase() >= 2 ? 2 : 1, 1, c))
                .vulnerableAfter();
        AttackPattern spiderling = new SummonAttack(() -> activeMinions() < MAX_ACTIVE_HATCHLINGS);
        this.patterns = List.of(scythe, new JumpSlamAttack(), spiderling, new WallCrawlAttack(scythe));
    }

    @Override
    protected void summon(Enemy minion) {
        minions.removeIf(m -> !m.isActive());
        minions.add(minion);
        super.summon(minion);
    }

    public int activeMinions() {
        return (int) minions.stream().filter(Enemy::isActive).count();
    }

    @Override
    protected void onReset() {
        super.onReset();
        minions.clear();
    }

    @Override
    protected List<AttackPattern> patternsForPhase(int phase) {
        return patterns;
    }
}
