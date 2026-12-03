package nangorblast.enemy;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import nangorblast.common.Direction;
import nangorblast.common.Position;

/**
 * Kelas dasar semua musuh (Normal Enemy dan Boss Enemy).
 *
 * Menggunakan Template Method: {@link #update(double, EnemyContext)} bersifat
 * final dan mengatur alur umum (cek aktif, perilaku spesifik, cek kontak),
 * sedangkan perilaku spesifik diisi subclass lewat {@link #tick}.
 *
 * Method yang mengubah state di-synchronized karena enemy di-update oleh
 * thread "enemy-loop" sementara damage bisa datang dari thread bomb/explosion.
 */
public abstract class Enemy {

    private static final AtomicInteger SEQ = new AtomicInteger();

    private final String id;
    private final Position spawnPosition;
    private final int initialHealth;
    private final double initialSpeed;
    private final int scoreValue;

    protected volatile Position position;
    protected volatile Direction direction = Direction.DOWN;
    protected volatile int health;
    protected volatile double speed;
    protected volatile boolean active = true;

    private double moveProgress;

    protected Enemy(Position spawn, int health, double speed, int scoreValue) {
        this.id = getClass().getSimpleName() + "#" + SEQ.incrementAndGet();
        this.spawnPosition = spawn;
        this.position = spawn;
        this.initialHealth = health;
        this.health = health;
        this.initialSpeed = speed;
        this.speed = speed;
        this.scoreValue = scoreValue;
    }

    /** Dipanggil game loop setiap tick. {@code dt} dalam detik. */
    public final synchronized void update(double dt, EnemyContext ctx) {
        if (!active) {
            return;
        }
        tick(dt, ctx);
        if (active) {
            ctx.damagePlayersAt(List.of(position), id + ":contact");
        }
    }

    /** Perilaku spesifik per jenis enemy. */
    protected abstract void tick(double dt, EnemyContext ctx);

    /** Simbol untuk dicetak di map (lihat legenda F07.2). */
    public abstract char symbol();

    /**
     * Terima damage dari explosion.
     *
     * @return true jika damage benar-benar diterima
     */
    public synchronized boolean takeDamage(DamageSource source) {
        if (!active || !canBeDamaged()) {
            return false;
        }
        health = Math.max(0, health - damageFrom(source));
        if (health == 0) {
            active = false;
            onDefeated();
        } else {
            onDamaged();
        }
        return true;
    }

    /** Hook: apakah enemy saat ini bisa menerima damage. */
    protected boolean canBeDamaged() {
        return true;
    }

    /** Hook: besar damage dari sumber tertentu. */
    protected int damageFrom(DamageSource source) {
        return 1;
    }

    protected void onDamaged() { }

    protected void onDefeated() { }

    /**
     * Enemy lanjutan yang muncul setelah enemy ini kalah
     * (dipakai Cerberus -> Altair).
     */
    public Optional<Enemy> nextStage() {
        return Optional.empty();
    }

    /** Kembalikan ke kondisi awal (F00.4 Restart). */
    public final synchronized void reset() {
        position = spawnPosition;
        health = initialHealth;
        speed = initialSpeed;
        direction = Direction.DOWN;
        active = true;
        moveProgress = 0;
        onReset();
    }

    protected void onReset() { }

    /** Hitung jumlah langkah tile yang boleh diambil di tick ini sesuai speed. */
    protected int consumeSteps(double dt) {
        moveProgress += dt * speed;
        int steps = (int) moveProgress;
        moveProgress -= steps;
        return steps;
    }

    /** Coba bergerak satu tile; gagal jika tile terhalang atau ditempati enemy lain. */
    protected boolean tryMove(Direction d, EnemyContext ctx) {
        direction = d;
        Position target = position.translate(d);
        if (ctx.isWalkable(target) && !ctx.isOccupiedByEnemy(target, this)) {
            position = target;
            return true;
        }
        return false;
    }

    // ----- getters -----

    public String getId() { return id; }

    public Position getPosition() { return position; }

    public Position getSpawnPosition() { return spawnPosition; }

    public Direction getDirection() { return direction; }

    public int getHealth() { return health; }

    public double getSpeed() { return speed; }

    public int getScoreValue() { return scoreValue; }

    public boolean isActive() { return active; }

    @Override
    public String toString() {
        return id + "@" + position + "[hp=" + health + (active ? "" : ",dead") + "]";
    }
}
