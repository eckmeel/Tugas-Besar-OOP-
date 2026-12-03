package nangorblast.bomb;

import java.util.Objects;
import java.util.function.Predicate;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.enemy.DamageSource;
import nangorblast.player.Player;

/**
 * Bomb yang sedang terpasang di map (F02).
 *
 * Alur hidup bomb: dipasang, fuse berkurang lewat {@link #tick(double)},
 * lalu meledak saat fuse habis atau saat {@link #trigger()} dipanggil
 * (DETONATE atau terkena ledakan bomb lain). {@link #explode()} memastikan
 * satu bomb hanya menghasilkan satu explosion.
 *
 * Bonus B02 Bomb Kick: bomb yang ditendang meluncur satu arah dengan
 * kecepatan {@link #KICK_SPEED} tile per detik sampai tile berikutnya
 * terhalang. Selama meluncur, fuse tetap berjalan seperti biasa.

 */
public abstract class Bomb {

    /** Kecepatan bomb yang ditendang, dalam tile per detik (B02). */
    public static final double KICK_SPEED = 8.0;

    protected final Player owner;
    protected final int blastRange;
    protected double fuseTime;

    /** Volatile karena dibaca thread enemy-loop, diubah thread game-loop saat meluncur. */
    private volatile Position position;
    private volatile Direction slideDirection;
    private double slideProgress;
    private volatile boolean active = true;
    private boolean triggered;

    protected Bomb(Player owner, Position position, int blastRange, double fuseTime) {
        this.owner = Objects.requireNonNull(owner);
        this.position = Objects.requireNonNull(position);
        this.blastRange = blastRange;
        this.fuseTime = fuseTime;
    }

    /**
     * Kurangi fuse sebanyak {@code dt} detik.
     *
     * @return true jika bomb siap meledak
     */
    public boolean tick(double dt) {
        if (!active) {
            return false;
        }
        fuseTime = Math.max(0, fuseTime - dt);
        return isReadyToExplode();
    }

    /** trigger bomb agar meledak sekarang (DETONATE atau rantai ledakan). */
    public void trigger() {
        if (active) {
            triggered = true;
        }
    }

    protected boolean isTriggered() {
        return triggered;
    }

    public boolean isReadyToExplode() {
        return active && (triggered || fuseTime <= 0);
    }

    /**
     * Tandai bomb sudah meledak. Hanya berhasil satu kali, sehingga bomb
     * yang terkena dua ledakan sekaligus tetap menghasilkan satu explosion.
     *
     * @return true jika pemanggil ini yang meledakkan bomb
     */
    public boolean explode() {
        if (!active) {
            return false;
        }
        active = false;
        return true;
    }

    // ------------------------------------------------------------------
    // B02 Bomb Kick
    // ------------------------------------------------------------------

    /** Mulai meluncur ke arah {@code d}. Bomb yang sudah meledak tidak bisa ditendang. */
    public void kick(Direction d) {
        if (active) {
            slideDirection = Objects.requireNonNull(d);
            slideProgress = 0;
        }
    }

    /**
     * Gerakkan bomb yang sedang meluncur sesuai waktu {@code dt}. Bomb
     * berhenti di tile terakhir yang bisa dimasuki jika tile berikutnya
     * terhalang (block, Gate CLOSED, batas map, bomb lain, enemy, atau player).
     *
     * @param canEnter true jika bomb boleh masuk ke tile tersebut
     * @return true jika posisi bomb berubah
     */
    public boolean slide(double dt, Predicate<Position> canEnter) {
        if (!active || slideDirection == null) {
            return false;
        }
        boolean moved = false;
        slideProgress += dt * KICK_SPEED;
        while (slideProgress >= 1 && slideDirection != null) {
            slideProgress -= 1;
            Position next = position.translate(slideDirection);
            if (canEnter.test(next)) {
                position = next;
                moved = true;
            } else {
                stop();
            }
        }
        return moved;
    }

    /** Hentikan luncuran. */
    public void stop() {
        slideDirection = null;
        slideProgress = 0;
    }

    public boolean isMoving() {
        return slideDirection != null;
    }

    public abstract int getBossDamage();

    public abstract boolean canDestroyReinforced();

    public abstract BombType getType();

    /** Sumber damage untuk EnemyController#damageAt(...). */
    public DamageSource getDamageSource() {
        return getType().damageSource();
    }

    public Position getPosition() { return position; }

    public Player getOwner() { return owner; }

    public int getBlastRange() { return blastRange; }

    public double getFuseTime() { return fuseTime; }

    public boolean isActive() { return active; }

    @Override
    public String toString() {
        return getType().label() + "Bomb@" + position + "[range=" + blastRange
                + ", fuse=" + String.format("%.2f", fuseTime) + (active ? "" : ", EXPLODED") + "]";
    }
}