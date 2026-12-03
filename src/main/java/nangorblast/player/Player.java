package nangorblast.player;

import java.util.function.Predicate;
import java.util.logging.Logger;

import nangorblast.bomb.BombType;
import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.core.Updatable;

/**
 * Player yang dikendalikan pemain (F01).
 * Kelas ini hanya mengurus
 * status player sendiri: posisi, nyawa, kapasitas bomb, jangkauan, kecepatan,
 * jenis bomb yang dipilih, dan invulnerability.
 */

public class Player implements Updatable {

    private static final Logger LOG = Logger.getLogger(Player.class.getName());

    public static final int INITIAL_LIVES = 3;
    public static final int MAX_LIVES = 5;
    public static final int INITIAL_BOMB_CAPACITY = 1;
    public static final int MAX_BOMB_CAPACITY = 3;
    public static final int INITIAL_BLAST_RANGE = 1;
    public static final int MAX_BLAST_RANGE = 5;

    /** Kecepatan awal dalam tile per detik. */
    public static final double BASE_SPEED = 4.0;
    /** Setiap Speed Up menambah 50% kecepatan awal, maksimal 2 kali (+100%). */
    public static final double SPEED_UP_BONUS = 0.5;
    public static final int MAX_SPEED_UPS = 2;

    public static final double INVULNERABLE_SECONDS = 1.5;

    private final Position spawnPosition;

    private Position position;
    private Direction direction;
    private int lives;
    private int bombCapacity;
    private int activeBombs;
    private int blastRange;
    private int speedUps;
    private boolean remoteUnlocked;
    private BombType selectedBombType;

    /** Sisa waktu kebal dalam detik. Player kebal selama nilainya > 0. */
    private double invulnerableTimer;
    /** Sisa waktu sebelum player boleh melangkah lagi (diatur oleh speed). */
    private double moveCooldown;

    private final int initialLives;

    public Player(Position spawnPosition) {
        this(spawnPosition, INITIAL_LIVES);
    }

    public Player(Position spawnPosition, int initialLives) {
        this.spawnPosition = spawnPosition;
        this.initialLives = Math.max(1, Math.min(MAX_LIVES, initialLives));
        reset();
    }

    // ------------------------------------------------------------------
    // Siklus permainan
    // ------------------------------------------------------------------

    /**(F00.4 Restart). */
    public synchronized void reset() {
        position = spawnPosition;
        direction = Direction.DOWN;
        lives = initialLives;
        bombCapacity = INITIAL_BOMB_CAPACITY;
        activeBombs = 0;
        blastRange = INITIAL_BLAST_RANGE;
        speedUps = 0;
        remoteUnlocked = false;
        selectedBombType = BombType.NORMAL;
        invulnerableTimer = 0;
        moveCooldown = 0;
    }

    /** Dipanggil setiap tick: kurangi timer kebal dan jeda langkah. */
    @Override
    public synchronized void update(double dt) {
        invulnerableTimer = Math.max(0, invulnerableTimer - dt);
        moveCooldown = Math.max(0, moveCooldown - dt);
    }

    // ------------------------------------------------------------------
    // F01.2.1 Pergerakan
    // ------------------------------------------------------------------

    public synchronized boolean tryMove(Direction d, Predicate<Position> canEnter, double terrainMultiplier) {
        direction = d;
        if (moveCooldown > 0) {
            return false; // belum waktunya melangkah sesuai speed
        }
        Position target = position.translate(d);
        if (!canEnter.test(target)) {
            return false;
        }
        position = target;
        double multiplier = terrainMultiplier > 0 ? terrainMultiplier : 1.0;
        moveCooldown = 1.0 / (getSpeed() * multiplier);
        return true;
    }

    public boolean tryMove(Direction d, Predicate<Position> canEnter) {
        return tryMove(d, canEnter, 1.0);
    }

    /** Hadapkan player ke arah {@code d} tanpa berpindah tile. */
    public synchronized void face(Direction d) {
        direction = d;
    }

    /** True jika player masih harus menunggu sebelum aksi langkah berikutnya. */
    public synchronized boolean isMoveCoolingDown() {
        return moveCooldown > 0;
    }

    /**
     * Pakai satu "jatah langkah" tanpa berpindah, misalnya saat menendang
     * bomb (B02), supaya tombol yang ditahan tidak menendang berkali-kali.
     */
    public synchronized void startMoveCooldown(double terrainMultiplier) {
        double multiplier = terrainMultiplier > 0 ? terrainMultiplier : 1.0;
        moveCooldown = 1.0 / (getSpeed() * multiplier);
    }

    // ------------------------------------------------------------------
    // F01.2.2 Nyawa dan F01.2.4 Respawn
    // ------------------------------------------------------------------

    /**
     * @return true jika nyawa benar-benar berkurang.
     *         {@link #isAlive()}, pemanggil harus memanggil {@link #respawnAt}.
     */
    public synchronized boolean takeDamage(String source) {
        if (lives <= 0 || isInvulnerable()) {
            return false;
        }
        lives--;
        // Langsung kebal supaya tidak kena dua kali sebelum respawn.
        invulnerableTimer = INVULNERABLE_SECONDS;
        LOG.info(() -> "Player terkena " + source + ", sisa nyawa " + lives);
        return true;
    }

    /**
     * Munculkan player dengan kebal 1,5 detik.
     */
    public synchronized void respawnAt(Position p) {
        position = p;
        direction = Direction.DOWN;
        moveCooldown = 0;
        invulnerableTimer = INVULNERABLE_SECONDS;
    }

    // ------------------------------------------------------------------
    // F01.2.5 Interaksi dengan Bomb dan F02.3 Pemilihan jenis bomb
    // ------------------------------------------------------------------

    /**
     * Pilih jenis bomb untuk pemasangan berikutnya. Pilihan berlaku sampai
     * diganti atau permainan di-restart.
     *
     * @return false jika memilih Remote Bomb sebelum mendapat Remote Detonator
     */
    public synchronized boolean selectBomb(BombType type) {
        if (type == BombType.REMOTE && !remoteUnlocked) {
            return false;
        }
        selectedBombType = type;
        return true;
    }

    /**
     * Ambil satu kapasitas bomb jika masih ada. Dicek dan dikurangi sekaligus
     * supaya tidak bisa memasang melebihi kapasitas.
     *
     * @return false jika kapasitas bomb penuh
     */
    public synchronized boolean reserveBomb() {
        if (activeBombs >= bombCapacity) {
            return false;
        }
        activeBombs++;
        return true;
    }

    /** Dipanggil ketika bomb milik player selesai meledak: kapasitas kembali. */
    public synchronized void releaseBomb() {
        activeBombs = Math.max(0, activeBombs - 1);
    }

    // ------------------------------------------------------------------
    // Efek Power-Up (F06). Mengembalikan false jika sudah maksimum.
    // ------------------------------------------------------------------

    public synchronized boolean addBombCapacity() {
        if (bombCapacity >= MAX_BOMB_CAPACITY) {
            return false;
        }
        bombCapacity++;
        return true;
    }

    public synchronized boolean addBlastRange() {
        if (blastRange >= MAX_BLAST_RANGE) {
            return false;
        }
        blastRange++;
        return true;
    }

    public synchronized boolean addSpeed() {
        if (speedUps >= MAX_SPEED_UPS) {
            return false;
        }
        speedUps++;
        return true;
    }

    public synchronized boolean addLife() {
        if (lives >= MAX_LIVES) {
            return false;
        }
        lives++;
        return true;
    }

    public synchronized boolean unlockRemote() {
        if (remoteUnlocked) {
            return false;
        }
        remoteUnlocked = true;
        return true;
    }

    // ------------------------------------------------------------------
    // Getter
    // ------------------------------------------------------------------

    public synchronized Position getPosition() { return position; }

    public Position getSpawnPosition() { return spawnPosition; }

    public synchronized Direction getDirection() { return direction; }

    public synchronized int getLives() { return lives; }

    public synchronized boolean isAlive() { return lives > 0; }

    public synchronized int getBombCapacity() { return bombCapacity; }

    public synchronized int getActiveBombs() { return activeBombs; }

    public synchronized int getBlastRange() { return blastRange; }

    public synchronized BombType getSelectedBombType() { return selectedBombType; }

    /** Kecepatan sekarang dalam tile per detik. */
    public synchronized double getSpeed() {
        return BASE_SPEED * (1 + SPEED_UP_BONUS * speedUps);
    }

    public synchronized boolean isInvulnerable() { return invulnerableTimer > 0; }

    public synchronized boolean isRemoteUnlocked() { return remoteUnlocked; }

    @Override
    public synchronized String toString() {
        return "Player@" + position + "[lives=" + lives + ", bomb=" + activeBombs + "/" + bombCapacity
                + ", range=" + blastRange + ", type=" + selectedBombType.label()
                + (isInvulnerable() ? ", INVULNERABLE" : "") + "]";
    }
}