package nangorblast.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Logger;

import nangorblast.core.exception.GameInitException;
import nangorblast.score.ScoreManager;

/**
 * Pusat permainan: inisialisasi (F00), skor (F08), dan alur permainan (F09).
 *
 * Isi dunia (map, player, enemy, bomb, dan seterusnya) dipegang oleh
 * {@link GameWorld}. GameManager mengatur state, timer, skor, perintah
 * pemain, loop yang berjalan, serta pengecekan WIN/LOSE.
 *
 * Concurrency:
 * - State disimpan di AtomicReference dan diganti dengan compareAndSet,
 *   sehingga pause dari thread input dan game over dari thread game-loop
 *   tidak bisa saling menimpa.
 * - Perintah dari thread input masuk ke BlockingQueue lalu diambil oleh
 *   thread game-loop setiap tick, jadi hanya thread game-loop yang
 *   mengubah dunia lewat {@link GameWorld#handle}.
 * - Tidak ada lock yang dipegang saat menjeda atau menghentikan loop,
 *   untuk menghindari deadlock dengan tick yang sedang berjalan.
 */
public class GameManager {

    private static final Logger LOG = Logger.getLogger(GameManager.class.getName());

    private final GameWorld world;
    private final ScoreManager scoreManager;
    private final GameTimer timer;
    private final AtomicReference<GameState> state = new AtomicReference<>(GameState.MENU);
    private final BlockingQueue<PlayerCommand> commands = new LinkedBlockingQueue<>();
    private final List<GameStateListener> stateListeners = new CopyOnWriteArrayList<>();
    private final List<TickLoop> runningLoops = new CopyOnWriteArrayList<>();

    private boolean worldInitialized;
    private Difficulty difficulty = Difficulty.MEDIUM;
    private volatile int bestScore;
    private volatile boolean newRecord;

    public GameManager(GameWorld world, ScoreManager scoreManager, GameTimer timer) {
        this.world = Objects.requireNonNull(world);
        this.scoreManager = Objects.requireNonNull(scoreManager);
        this.timer = Objects.requireNonNull(timer);
        world.addEventListener(scoreManager);
    }

    public GameManager(GameWorld world) {
        this(world, new ScoreManager(), new GameTimer(GameConfig.INITIAL_TIME_SECONDS));
    }

    // ------------------------------------------------------------------
    // F00 - Inisialisasi dan restart
    // ------------------------------------------------------------------

    /**
     * Mulai permainan baru (F00.2): siapkan dunia, skor 0, timer 300 detik,
     * lalu jalankan game loop dan loop milik dunia. State menjadi PLAYING.
     *
     * @param gameLoop loop utama yang memanggil {@link #tick(double)}
     * @throws GameInitException jika dunia gagal disiapkan, misalnya map tidak valid
     */
    public void startGame(TickLoop gameLoop) throws GameInitException {
        startGame(gameLoop, difficulty);
    }

    public void startGame(TickLoop gameLoop, Difficulty chosen) throws GameInitException {
        if (state.get() != GameState.MENU) {
            throw new IllegalStateException("Permainan hanya bisa dimulai dari MENU, sekarang " + state.get());
        }
        if (worldInitialized && chosen == difficulty) {
            world.reset();
        } else {
            world.setDifficulty(chosen);
            world.initialize();
            worldInitialized = true;
            difficulty = chosen;
        }
        scoreManager.reset();
        timer.setInitialSeconds(chosen.timeSeconds());
        commands.clear();

        changeState(GameState.MENU, GameState.PLAYING);

        runningLoops.clear();
        runningLoops.add(gameLoop);
        runningLoops.addAll(world.backgroundLoops());
        runningLoops.forEach(TickLoop::start);
        LOG.info("Permainan dimulai");
    }

    /**
     * Restart (F00.4): kembalikan dunia, skor, dan timer ke kondisi awal.
     * Hanya bisa dari PAUSED, karena saat itu semua loop sudah berhenti sejenak.
     */
    public void restartGame() {
        if (state.get() != GameState.PAUSED) {
            LOG.warning("Restart diabaikan, state sekarang " + state.get());
            return;
        }
        world.reset();
        scoreManager.reset();
        timer.reset();
        commands.clear();
        LOG.info("Permainan di-restart");
        resumeGame();
    }

    // ------------------------------------------------------------------
    // F09 - Alur permainan
    // ------------------------------------------------------------------

    /** Dipanggil thread input. Perintah dijalankan pada tick berikutnya. */
    public void submit(GameCommand command) {
        submit(PlayerCommand.of(command));
    }

    /** Perintah milik pemain tertentu (B04 Local Multiplayer). */
    public void submit(PlayerCommand command) {
        if (state.get() == GameState.PLAYING) {
            commands.offer(command);
        }
    }

    /**
     * Satu siklus Game Process (F09.3), dipanggil thread game-loop:
     * jalankan perintah pemain, perbarui dunia dan timer, lalu cek game over.
     */
    public void tick(double dt) {
        if (state.get() != GameState.PLAYING) {
            return;
        }
        PlayerCommand command;
        while ((command = commands.poll()) != null) {
            world.handle(command);
        }
        world.update(dt);
        timer.update(dt);
        checkGameOver();
    }

    /** F09.4: cek kondisi LOSE lalu WIN setelah setiap siklus. */
    public void checkGameOver() {
        if (world.playerLives() <= 0 || timer.isTimeUp()) {
            endGame(GameState.LOSE);
        } else if (world.isWinConditionMet()) {
            endGame(GameState.WIN);
        }
    }

    /** Akhiri permainan dengan WIN atau LOSE, hentikan semua loop. */
    public void endGame(GameState result) {
        if (!result.isGameOver()) {
            throw new IllegalArgumentException("Hasil akhir harus WIN atau LOSE: " + result);
        }
        if (!transition(GameState.PLAYING, result)) {
            return;
        }
        if (result == GameState.WIN) {
            scoreManager.applyWinBonus(world.playerLives(), timer.secondsLeft());
        }
        stopLoops();
        LOG.info(() -> "Permainan berakhir: " + result + ", skor " + scoreManager.getScore());
        notifyState(GameState.PLAYING, result);
    }

    /** F09.5: jeda semua proses permainan, termasuk timer, enemy, dan bomb. */
    public boolean pauseGame() {
        if (!changeState(GameState.PLAYING, GameState.PAUSED)) {
            return false;
        }
        runningLoops.forEach(TickLoop::pause);
        LOG.info("Permainan dijeda");
        return true;
    }

    /** Lanjutkan permainan dengan kondisi terakhir sebelum dijeda. */
    public boolean resumeGame() {
        if (!changeState(GameState.PAUSED, GameState.PLAYING)) {
            return false;
        }
        runningLoops.forEach(TickLoop::resume);
        LOG.info("Permainan dilanjutkan");
        return true;
    }

    /** Kembali ke menu utama dari PLAYING, PAUSED, WIN, atau LOSE. */
    public void backToMenu() {
        GameState current = state.get();
        if (current == GameState.MENU) {
            return;
        }
        stopLoops();
        if (changeState(current, GameState.MENU)) {
            LOG.info("Kembali ke menu utama");
        }
    }

    private void stopLoops() {
        List<TickLoop> loops = new ArrayList<>(runningLoops);
        runningLoops.clear();
        loops.forEach(TickLoop::stop);
    }

    // ------------------------------------------------------------------
    // State
    // ------------------------------------------------------------------

    /**
     * Ganti state hanya jika state sekarang masih {@code expected} dan
     * perpindahannya diizinkan {@link GameState#canTransitionTo}, lalu
     * beri tahu listener.
     */
    private boolean changeState(GameState expected, GameState next) {
        if (!transition(expected, next)) {
            return false;
        }
        notifyState(expected, next);
        return true;
    }

    private boolean transition(GameState expected, GameState next) {
        return expected.canTransitionTo(next) && state.compareAndSet(expected, next);
    }

    private void notifyState(GameState previous, GameState current) {
        for (GameStateListener listener : stateListeners) {
            listener.onStateChanged(previous, current);
        }
    }

    public void addStateListener(GameStateListener listener) {
        stateListeners.add(listener);
    }

    // ------------------------------------------------------------------
    // Getter untuk tampilan
    // ------------------------------------------------------------------

    public GameState getState() {
        return state.get();
    }

    public void setRecord(int best, boolean isNew) {
        bestScore = best;
        newRecord = isNew;
    }

    public int getBestScore() {
        return bestScore;
    }

    public boolean isNewRecord() {
        return newRecord;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public GameWorld getWorld() {
        return world;
    }

    public int getScore() {
        return scoreManager.getScore();
    }

    public int getWinBonus() {
        return scoreManager.getLastWinBonus();
    }

    public int getSecondsLeft() {
        return timer.secondsLeft();
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }
}
