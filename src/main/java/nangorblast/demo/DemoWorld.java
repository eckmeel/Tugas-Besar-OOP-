package nangorblast.demo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import nangorblast.common.Position;
import nangorblast.core.GameCommand;
import nangorblast.core.GameEventListener;
import nangorblast.core.GameWorld;
import nangorblast.core.TickLoop;
import nangorblast.score.ScoreManager;

/**
 * DUNIA SEMENTARA untuk mencoba Core (menu, game loop, timer, skor, pause,
 * restart, WIN/LOSE) sebelum modul Player, Bomb, Enemy, dan Map digabung.
 *
 * Aturan di sini disederhanakan dan BUKAN aturan permainan sebenarnya:
 * - musuh diam di tempat dan langsung kalah jika player menabraknya,
 * - bomb belum ada; tombol pilih bomb hanya mengubah tulisan di layar,
 * - Switch (S) membuka/menutup semua Gate, Water (W) bisa dilewati.
 *
 * Saat integrasi, kelas ini diganti oleh kelas yang menggabungkan modul
 * semua anggota dan meng-implement {@link GameWorld}.
 */
public class DemoWorld implements GameWorld {

    private static final String[] LAYOUT = {
        "##############",
        "#P...W...D..X#",
        "#.##W##.##.E.#",
        "#..SWG...D...#",
        "###WWW##.##..#",
        "#.E.W...#....#",
        "#D..G...W..B.#",
        "#...S.E.W....#",
        "#E......D...E#",
        "##############",
    };

    private final List<GameEventListener> listeners = new CopyOnWriteArrayList<>();

    private char[][] terrain;
    private Position spawn;
    private Position player;
    private final Set<Position> enemies = new HashSet<>();
    private Position boss;
    private boolean gatesOpen;
    private int lives;
    private String bombLabel;

    @Override
    public synchronized void initialize() {
        reset();
    }

    @Override
    public synchronized void reset() {
        terrain = new char[LAYOUT.length][];
        enemies.clear();
        boss = null;
        for (int y = 0; y < LAYOUT.length; y++) {
            terrain[y] = LAYOUT[y].toCharArray();
            for (int x = 0; x < terrain[y].length; x++) {
                char c = terrain[y][x];
                Position p = new Position(x, y);
                switch (c) {
                    case 'P' -> spawn = p;
                    case 'E' -> enemies.add(p);
                    case 'B' -> boss = p;
                    default -> { continue; }
                }
                terrain[y][x] = '.';
            }
        }
        player = spawn;
        gatesOpen = false;
        lives = 3;
        bombLabel = "Normal";
    }

    @Override
    public synchronized void handle(GameCommand command) {
        command.direction().ifPresent(d -> move(player.translate(d)));
        switch (command) {
            case SELECT_NORMAL_BOMB -> bombLabel = "Normal";
            case SELECT_PUMPED_BOMB -> bombLabel = "Pumped";
            case SELECT_REMOTE_BOMB -> bombLabel = "Remote";
            default -> { }
        }
    }

    private void move(Position target) {
        if (!isWalkable(target)) {
            return;
        }
        if (enemies.remove(target)) {
            notifyDefeated(ScoreManager.NORMAL_ENEMY_SCORE);
        } else if (target.equals(boss)) {
            boss = null;
            notifyDefeated(ScoreManager.BOSS_SCORE);
        }
        player = target;
        if (tileAt(target) == 'S') {
            gatesOpen = !gatesOpen;
        }
    }

    private boolean isWalkable(Position p) {
        char c = tileAt(p);
        return switch (c) {
            case '#', 'D' -> false;
            case 'G' -> gatesOpen;
            default -> true;
        };
    }

    private char tileAt(Position p) {
        if (p.y() < 0 || p.y() >= terrain.length || p.x() < 0 || p.x() >= terrain[p.y()].length) {
            return '#';
        }
        return terrain[p.y()][p.x()];
    }

    private void notifyDefeated(int score) {
        for (GameEventListener l : listeners) {
            l.onEnemyDefeated(score);
        }
    }

    @Override
    public void update(double dt) {
        // Di dunia sebenarnya: fuse bomb, explosion, dan mekanisme map diperbarui di sini.
    }

    @Override
    public List<TickLoop> backgroundLoops() {
        // Di dunia sebenarnya: Enemy Loop milik modul Enemy dikembalikan di sini.
        return List.of();
    }

    @Override
    public void addEventListener(GameEventListener listener) {
        listeners.add(listener);
    }

    @Override
    public synchronized int playerLives() {
        return lives;
    }

    @Override
    public synchronized boolean isPlayerAtExit() {
        return tileAt(player) == 'X';
    }

    @Override
    public synchronized boolean allEnemiesDefeated() {
        return enemies.isEmpty() && boss == null;
    }

    @Override
    public synchronized List<String> mapLines() {
        List<String> lines = new ArrayList<>();
        for (int y = 0; y < terrain.length; y++) {
            StringBuilder sb = new StringBuilder();
            for (int x = 0; x < terrain[y].length; x++) {
                Position p = new Position(x, y);
                char c = terrain[y][x];
                if (p.equals(player)) {
                    c = 'P';
                } else if (p.equals(boss)) {
                    c = 'B';
                } else if (enemies.contains(p)) {
                    c = 'E';
                } else if (c == 'G' && gatesOpen) {
                    c = 'g';
                }
                sb.append(c);
            }
            lines.add(sb.toString());
        }
        return lines;
    }

    @Override
    public synchronized String selectedBombLabel() {
        return bombLabel;
    }
}
