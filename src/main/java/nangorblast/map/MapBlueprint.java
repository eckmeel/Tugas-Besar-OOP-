package nangorblast.map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import nangorblast.common.Position;

/**
 * Hasil baca layout map sebelum divalidasi dan sebelum menjadi {@link GameMap}.
 *
 * Isinya dipisah menjadi dua bagian:
 * - terrain: simbol lantai dan block per baris ('P', 'E', 'B', dan Power-Up
 *   sudah diganti '.')
 * - titik spawn Player, Normal Enemy, Boss, dan Power-Up awal.
 *
 * Pemisahan ini membuat validator (F00.3) bisa memeriksa spawn secara nyata,
 * misalnya spawn yang menimpa block atau dua spawn di tile yang sama.
 * Objek ini immutable.
 */
public final class MapBlueprint {

    private final MapTheme theme;
    private final List<String> terrain;
    private final List<Position> playerSpawns;
    private final List<Position> enemySpawns;
    private final List<Position> bossSpawns;
    private final Map<Position, Character> powerUps;

    public MapBlueprint(MapTheme theme, List<String> terrain, List<Position> playerSpawns,
                        List<Position> enemySpawns, List<Position> bossSpawns,
                        Map<Position, Character> powerUps) {
        this.theme = Objects.requireNonNull(theme, "theme");
        this.terrain = List.copyOf(terrain);
        this.playerSpawns = List.copyOf(playerSpawns);
        this.enemySpawns = List.copyOf(enemySpawns);
        this.bossSpawns = List.copyOf(bossSpawns);
        this.powerUps = Collections.unmodifiableMap(new LinkedHashMap<>(powerUps));
    }

    /**
     * Pisahkan layout mentah (simbol legenda F07.2) menjadi terrain dan titik
     * spawn. Tidak melempar exception; kesalahan dilaporkan oleh validator.
     */
    public static MapBlueprint fromLayout(List<String> rows, MapTheme theme) {
        List<String> terrain = new ArrayList<>();
        List<Position> players = new ArrayList<>();
        List<Position> enemies = new ArrayList<>();
        List<Position> bosses = new ArrayList<>();
        Map<Position, Character> powerUps = new LinkedHashMap<>();
        for (int y = 0; y < rows.size(); y++) {
            char[] row = rows.get(y).toCharArray();
            for (int x = 0; x < row.length; x++) {
                Position p = new Position(x, y);
                char c = row[x];
                boolean entity = true;
                switch (c) {
                    case MapSymbols.PLAYER -> players.add(p);
                    case MapSymbols.NORMAL_ENEMY -> enemies.add(p);
                    case MapSymbols.BOSS -> bosses.add(p);
                    default -> {
                        if (MapSymbols.isPowerUp(c)) {
                            powerUps.put(p, c);
                        } else {
                            entity = false;
                        }
                    }
                }
                if (entity) {
                    row[x] = TileType.FLOOR.symbol();
                }
            }
            terrain.add(new String(row));
        }
        return new MapBlueprint(theme, terrain, players, enemies, bosses, powerUps);
    }

    /** Simbol terrain di posisi tersebut, atau '\0' jika di luar layout. */
    public char terrainAt(Position p) {
        if (p.y() < 0 || p.y() >= terrain.size()) {
            return '\0';
        }
        String row = terrain.get(p.y());
        return p.x() >= 0 && p.x() < row.length() ? row.charAt(p.x()) : '\0';
    }

    /** Semua posisi terrain dengan simbol tertentu, urut baris lalu kolom. */
    public List<Position> positionsOf(char symbol) {
        List<Position> out = new ArrayList<>();
        for (int y = 0; y < terrain.size(); y++) {
            String row = terrain.get(y);
            for (int x = 0; x < row.length(); x++) {
                if (row.charAt(x) == symbol) {
                    out.add(new Position(x, y));
                }
            }
        }
        return out;
    }

    /**
     * Layout lengkap dengan 'P', 'E', 'B', dan Power-Up ditaruh kembali.
     * Format ini yang diterima {@code EnemySpawner.spawnInto(...)} milik F05.
     */
    public List<String> layoutLines() {
        List<char[]> rows = new ArrayList<>();
        for (String row : terrain) {
            rows.add(row.toCharArray());
        }
        powerUps.forEach((p, c) -> put(rows, p, c));
        enemySpawns.forEach(p -> put(rows, p, MapSymbols.NORMAL_ENEMY));
        bossSpawns.forEach(p -> put(rows, p, MapSymbols.BOSS));
        playerSpawns.forEach(p -> put(rows, p, MapSymbols.PLAYER));
        return rows.stream().map(String::new).toList();
    }

    private static void put(List<char[]> rows, Position p, char c) {
        if (p.y() >= 0 && p.y() < rows.size() && p.x() >= 0 && p.x() < rows.get(p.y()).length) {
            rows.get(p.y())[p.x()] = c;
        }
    }

    /** Jumlah baris layout. */
    public int height() {
        return terrain.size();
    }

    /** Panjang baris ke-{@code y}. */
    public int rowLength(int y) {
        return terrain.get(y).length();
    }

    public MapTheme theme() {
        return theme;
    }

    public List<String> terrain() {
        return terrain;
    }

    public List<Position> playerSpawns() {
        return playerSpawns;
    }

    public List<Position> enemySpawns() {
        return enemySpawns;
    }

    public List<Position> bossSpawns() {
        return bossSpawns;
    }

    /** Power-Up yang ditaruh langsung di layout (F06: "ditempatkan pada lokasi tertentu"). */
    public Map<Position, Character> powerUps() {
        return powerUps;
    }
}
