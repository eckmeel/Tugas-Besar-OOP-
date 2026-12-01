package nangorblast.enemy;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import nangorblast.common.Position;
import nangorblast.enemy.boss.Boss;
import nangorblast.enemy.exception.EnemySpawnException;

/**
 * "Enemy Loop" pada F09.3: memperbarui seluruh Normal Enemy dan Boss secara
 * berkala di thread terpisah bernama {@code enemy-loop}.
 *
 * Dua cara pakai:
 * <ol>
 *   <li>{@link #start()} -> berjalan sendiri di thread enemy-loop (concurrency).</li>
 *   <li>Panggil {@link #tick(double)} manual dari game loop utama (dipakai test).</li>
 * </ol>
 */
public class EnemyController implements AutoCloseable {

    public static final long TICK_MILLIS = 50;

    private static final Logger LOG = System.getLogger(EnemyController.class.getName());

    private final EnemyContext ctx;
    private final EnemyRegistry<Enemy> enemies = new EnemyRegistry<>();
    private final List<Enemy> initialRoster = new CopyOnWriteArrayList<>();
    private final List<EnemyEventListener> listeners = new CopyOnWriteArrayList<>();
    private final AtomicBoolean paused = new AtomicBoolean(false);
    private final Object lifecycleLock = new Object();

    private ScheduledExecutorService executor;
    private volatile long lastTickNanos;

    public EnemyController(EnemyContext ctx) {
        this.ctx = ctx;
    }

    // ================= setup =================

    /** Daftarkan enemy awal dari map (validasi titik spawn, F00.3). */
    public void register(Enemy enemy) throws EnemySpawnException {
        Position p = enemy.getSpawnPosition();
        if (!ctx.inBounds(p)) {
            throw new EnemySpawnException(p, "di luar map");
        }
        if (!ctx.isWalkable(p)) {
            throw new EnemySpawnException(p, "tile tidak dapat dilalui");
        }
        if (enemies.isOccupied(p, enemy)) {
            throw new EnemySpawnException(p, "sudah ditempati enemy lain");
        }
        initialRoster.add(enemy);
        enemies.add(enemy);
        fireSpawned(enemy);
    }

    public void addListener(EnemyEventListener listener) {
        listeners.add(listener);
    }

    // ================= lifecycle (concurrency) =================

    public void start() {
        synchronized (lifecycleLock) {
            if (executor != null) {
                return;
            }
            executor = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "enemy-loop");
                t.setDaemon(true);
                return t;
            });
            lastTickNanos = System.nanoTime();
            executor.scheduleAtFixedRate(this::scheduledTick, 0, TICK_MILLIS, TimeUnit.MILLISECONDS);
            LOG.log(Level.DEBUG, "enemy-loop started");
        }
    }

    private void scheduledTick() {
        long now = System.nanoTime();
        double dt = (now - lastTickNanos) / 1_000_000_000.0;
        lastTickNanos = now;
        try {
            tick(dt);
        } catch (RuntimeException e) {
            // Exception di scheduled task akan menghentikan loop diam-diam, jadi log di sini.
            LOG.log(Level.ERROR, "Error di enemy-loop", e);
        }
    }

    /** F09.5: saat PAUSED seluruh pergerakan & timer serangan berhenti. */
    public void pause() {
        paused.set(true);
    }

    public void resume() {
        lastTickNanos = System.nanoTime(); // jangan hitung waktu selama pause
        paused.set(false);
    }

    public boolean isPaused() {
        return paused.get();
    }

    public void stop() {
        synchronized (lifecycleLock) {
            if (executor != null) {
                executor.shutdownNow();
                executor = null;
                LOG.log(Level.DEBUG, "enemy-loop stopped");
            }
        }
    }

    @Override
    public void close() {
        stop();
    }

    // ================= game logic =================

    /** Perbarui seluruh enemy sebanyak {@code dt} detik. */
    public void tick(double dt) {
        if (paused.get()) {
            return;
        }
        for (Enemy e : enemies.active()) {
            e.update(dt, ctx);
            if (e instanceof Boss boss) {
                for (Enemy minion : boss.drainSpawns()) {
                    spawn(minion);
                }
            }
        }
    }

    /**
     * Dipanggil modul Explosion (F03) SATU KALI per aktivasi explosion dengan
     * seluruh tile yang terkena. Normal Enemy selalu kena, Boss hanya ketika rentan.
     *
     * @return daftar enemy yang benar-benar menerima damage
     */
    public List<Enemy> damageAt(Collection<Position> tiles, DamageSource source) {
        Set<Position> area = new HashSet<>(tiles);
        List<Enemy> hit = new ArrayList<>();
        for (Enemy e : enemies.active()) {
            if (area.contains(e.getPosition()) && e.takeDamage(source)) {
                hit.add(e);
                if (!e.isActive()) {
                    handleDefeat(e);
                }
            }
        }
        return hit;
    }

    private void handleDefeat(Enemy e) {
        LOG.log(Level.DEBUG, "{0} dikalahkan (+{1})", e.getId(), e.getScoreValue());
        for (EnemyEventListener l : listeners) {
            l.onEnemyDefeated(e, e.getScoreValue());
        }
        e.nextStage().ifPresent(this::spawn);
    }

    private void spawn(Enemy e) {
        enemies.add(e);
        fireSpawned(e);
    }

    private void fireSpawned(Enemy e) {
        for (EnemyEventListener l : listeners) {
            l.onEnemySpawned(e);
        }
    }

    /** F00.4 Restart: kembalikan enemy awal, buang Hatchling / Altair hasil spawn. */
    public void reset() {
        enemies.clear();
        for (Enemy e : initialRoster) {
            e.reset();
            enemies.add(e);
        }
        lastTickNanos = System.nanoTime();
    }

    // ================= query (untuk render, F09.4 Game Over, dan EnemyContext) =================

    /** Syarat WIN (sebagian): seluruh Normal Enemy, Hatchling, dan Boss sudah kalah. */
    public boolean allDefeated() {
        return enemies.activeCount() == 0;
    }

    public List<Enemy> activeEnemies() {
        return enemies.active();
    }

    public List<Boss> activeBosses() {
        return enemies.ofType(Boss.class);
    }

    public Optional<Enemy> enemyAt(Position p) {
        return enemies.findAt(p);
    }

    /** Dipakai implementasi {@link EnemyContext#isOccupiedByEnemy}. */
    public boolean isOccupied(Position p, Enemy except) {
        return enemies.isOccupied(p, except);
    }

    /** Tile yang perlu dicetak '!' oleh renderer. */
    public Set<Position> warningTiles() {
        Set<Position> out = new LinkedHashSet<>();
        for (Boss b : activeBosses()) {
            out.addAll(b.warningTiles());
        }
        return out;
    }

    /** Tile serangan boss yang sedang aktif. */
    public Set<Position> attackTiles() {
        Set<Position> out = new LinkedHashSet<>();
        for (Boss b : activeBosses()) {
            out.addAll(b.attackTiles());
        }
        return out;
    }
}
