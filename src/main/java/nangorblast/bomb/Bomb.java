package nangorblast.bomb;

import java.util.Objects;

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

 */
public abstract class Bomb {

    protected final Player owner;
    protected final int blastRange;
    protected double fuseTime;

    private final Position position;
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