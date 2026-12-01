package nangorblast.block;

import java.util.Objects;
import java.util.Optional;

import nangorblast.common.Position;

/**
 * Kelas dasar semua Block (F04.1).
 *
 * Atribut wajib spesifikasi: {@code position} dan {@code active}.
 * Block yang masih active menghalangi pergerakan dan menghentikan Explosion.
 * Setelah hancur (active = false) tile-nya bisa dilalui.
 *
 * Template Method: {@link #receiveBlast(BlastPower)} bersifat final dan
 * mengatur alur yang sama untuk semua block (sudah hancur? bisa dihancurkan
 * ledakan ini? tandai hancur), sedangkan keputusan "bisa dihancurkan atau
 * tidak" diserahkan ke subclass lewat {@link #canBeDestroyedBy(BlastPower)}.
 *
 * Thread-safety: {@code active} volatile karena dibaca thread enemy-loop
 * (cek tile bisa dilalui) dan ditulis thread game-loop (Explosion).
 */
public abstract class Block {

    private final Position position;
    private volatile boolean active = true;

    protected Block(Position position) {
        this.position = Objects.requireNonNull(position, "position");
    }

    /** Apakah ledakan dengan kekuatan ini dapat menghancurkan block. */
    protected abstract boolean canBeDestroyedBy(BlastPower power);

    /** Simbol legenda F07.2 selama block masih ada di map. */
    public abstract char symbol();

    /** Nama jenis block untuk pesan dan log. */
    public abstract String typeName();

    /**
     * Block terkena penyebaran Explosion.
     *
     * @return {@link BlastOutcome#PASS} jika block sudah hancur sebelumnya,
     *         {@link BlastOutcome#DESTROYED} jika hancur karena ledakan ini,
     *         {@link BlastOutcome#STOPPED} jika block menahan ledakan
     */
    public final synchronized BlastOutcome receiveBlast(BlastPower power) {
        Objects.requireNonNull(power, "power");
        if (!active) {
            return BlastOutcome.PASS;
        }
        if (!canBeDestroyedBy(power)) {
            return BlastOutcome.STOPPED;
        }
        active = false;
        onDestroyed();
        return BlastOutcome.DESTROYED;
    }

    /** Hook setelah block hancur. */
    protected void onDestroyed() { }

    /** Kembalikan block ke kondisi awal (F00.4 Restart). */
    public final synchronized void reset() {
        active = true;
        onReset();
    }

    /** Hook saat restart. */
    protected void onReset() { }

    /** Menghalangi Player dan Enemy selama block masih ada. */
    public boolean blocksMovement() {
        return active;
    }

    /** Menghentikan penyebaran Explosion selama block masih ada. */
    public boolean blocksExplosion() {
        return active;
    }

    /** Apakah Bomb boleh diletakkan di tile block ini. */
    public boolean canHoldBomb() {
        return !active;
    }

    /**
     * Ambil item tersembunyi yang muncul setelah block hancur, lalu kosongkan.
     * Default: block tidak menyimpan item. {@link DestructibleBlock} menimpa method ini.
     *
     * @param type tipe item yang diharapkan, misalnya {@code PowerUpType.class}
     */
    public <T extends HiddenItem> Optional<T> takeDrop(Class<T> type) {
        return Optional.empty();
    }

    public final Position getPosition() {
        return position;
    }

    public final boolean isActive() {
        return active;
    }

    @Override
    public String toString() {
        return typeName() + position + (active ? "" : "[hancur]");
    }
}
