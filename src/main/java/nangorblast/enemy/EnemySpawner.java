package nangorblast.enemy;

import java.util.ArrayList;
import java.util.List;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.enemy.exception.EnemySpawnException;

/**
 * Membuat seluruh enemy dari layout map (simbol legenda F07.2):
 * setiap 'E' menjadi satu Normal Enemy dan 'B' menjadi Boss sesuai tipe map.
 *
 * Normal Enemy dibuat bergantian PATROL dan CHASE (3 patrol + 2 chase).
 * Jalur patrol dibuat otomatis: bolak-balik di sepanjang lorong lurus
 * terpanjang (maksimal {@value #PATROL_REACH} tile ke tiap arah) di sekitar
 * titik spawn.
 *
 * Contoh pemakaian saat integrasi:
 * <pre>
 *   EnemyController enemies = new EnemyController(map);
 *   EnemySpawner.spawnInto(enemies, map.layoutLines(), BossType.LEVIATHAN);
 * </pre>
 */
public final class EnemySpawner {

    /** Jumlah Normal Enemy wajib per map (F00.3). */
    public static final int NORMAL_ENEMY_COUNT = 5;
    /** Jumlah titik spawn boss wajib per map (F00.3). */
    public static final int BOSS_COUNT = 1;
    /** Jangkauan jalur patrol dari titik spawn ke tiap arah. */
    public static final int PATROL_REACH = 3;

    /** Tile yang tidak bisa dilalui enemy pada layout awal. */
    private static final String BLOCKING = "#DRG";

    private EnemySpawner() { }

    /**
     * Buat seluruh enemy dari layout lalu daftarkan ke controller.
     *
     * @return daftar enemy yang berhasil didaftarkan
     * @throws EnemySpawnException jika jumlah 'E'/'B' tidak sesuai spesifikasi
     *                             atau ada titik spawn yang tidak valid
     */
    public static List<Enemy> spawnInto(EnemyController controller, List<String> layout, BossType bossType)
            throws EnemySpawnException {
        List<Enemy> enemies = create(layout, bossType);
        for (Enemy e : enemies) {
            controller.register(e);
        }
        return enemies;
    }

    /** Buat enemy dari layout tanpa mendaftarkannya. */
    public static List<Enemy> create(List<String> layout, BossType bossType) throws EnemySpawnException {
        List<Position> normals = find(layout, 'E');
        List<Position> bosses = find(layout, 'B');
        if (normals.size() != NORMAL_ENEMY_COUNT) {
            throw new EnemySpawnException(
                    "map harus punya tepat " + NORMAL_ENEMY_COUNT + " Normal Enemy, ditemukan " + normals.size());
        }
        if (bosses.size() != BOSS_COUNT) {
            throw new EnemySpawnException(
                    "map harus punya tepat " + BOSS_COUNT + " Boss, ditemukan " + bosses.size());
        }

        List<Enemy> out = new ArrayList<>();
        for (int i = 0; i < normals.size(); i++) {
            Position spawn = normals.get(i);
            EnemyFactory.Behavior behavior = i % 2 == 0 ? EnemyFactory.Behavior.PATROL : EnemyFactory.Behavior.CHASE;
            out.add(EnemyFactory.normal(behavior, spawn, patrolPath(layout, spawn)));
        }
        out.add(EnemyFactory.boss(bossType, bosses.get(0)));
        return out;
    }

    /**
     * Jalur patrol bolak-balik di lorong lurus terpanjang (horizontal atau
     * vertikal) yang melewati {@code spawn}.
     */
    static List<Position> patrolPath(List<String> layout, Position spawn) {
        Position left = reach(layout, spawn, Direction.LEFT);
        Position right = reach(layout, spawn, Direction.RIGHT);
        Position up = reach(layout, spawn, Direction.UP);
        Position down = reach(layout, spawn, Direction.DOWN);
        int horizontal = right.x() - left.x();
        int vertical = down.y() - up.y();
        if (horizontal == 0 && vertical == 0) {
            return List.of(spawn);
        }
        return horizontal >= vertical ? List.of(left, right) : List.of(up, down);
    }

    private static Position reach(List<String> layout, Position from, Direction d) {
        Position cur = from;
        for (int i = 0; i < PATROL_REACH; i++) {
            Position next = cur.translate(d);
            if (!walkable(layout, next)) {
                break;
            }
            cur = next;
        }
        return cur;
    }

    private static boolean walkable(List<String> layout, Position p) {
        if (p.y() < 0 || p.y() >= layout.size()) {
            return false;
        }
        String row = layout.get(p.y());
        return p.x() >= 0 && p.x() < row.length() && BLOCKING.indexOf(row.charAt(p.x())) < 0;
    }

    private static List<Position> find(List<String> layout, char symbol) {
        List<Position> out = new ArrayList<>();
        for (int y = 0; y < layout.size(); y++) {
            String row = layout.get(y);
            for (int x = 0; x < row.length(); x++) {
                if (row.charAt(x) == symbol) {
                    out.add(new Position(x, y));
                }
            }
        }
        return out;
    }
}
