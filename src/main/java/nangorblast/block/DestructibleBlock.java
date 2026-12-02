package nangorblast.block;

import java.util.Objects;
import java.util.Optional;

import nangorblast.common.Position;

/**
 * Destructible Block 'D' (F04.2.2): hancur oleh Explosion jenis apa pun,
 * menghalangi pergerakan selama masih ada, menghentikan Explosion pada
 * tilenya, dan dapat menyimpan satu item (Power-Up) yang muncul setelah hancur.
 *
 * Peluang 30% dan pemilihan jenis Power-Up (F06.3) BUKAN urusan kelas ini;
 * itu milik modul Power-Up. Kelas ini hanya menyimpan item yang dititipkan
 * lewat {@link #hide(HiddenItem)}.
 */
public class DestructibleBlock extends Block {

    public static final char SYMBOL = 'D';

    private HiddenItem initialItem;
    private HiddenItem hiddenItem;

    public DestructibleBlock(Position position) {
        super(position);
    }

    @Override
    protected boolean canBeDestroyedBy(BlastPower power) {
        return true;
    }

    /**
     * Titipkan item yang akan muncul ketika block hancur. Item ini juga
     * dikembalikan saat restart.
     *
     * @throws IllegalStateException jika block sudah hancur
     */
    public synchronized void hide(HiddenItem item) {
        Objects.requireNonNull(item, "item");
        if (!isActive()) {
            throw new IllegalStateException("Tidak bisa menitipkan item pada block yang sudah hancur: " + this);
        }
        initialItem = item;
        hiddenItem = item;
    }

    /** Item yang sedang tersimpan, tanpa mengambilnya. */
    public synchronized Optional<HiddenItem> peekHiddenItem() {
        return Optional.ofNullable(hiddenItem);
    }

    /**
     * Ambil item setelah block hancur. Kosong jika block belum hancur, tidak
     * menyimpan item, item sudah diambil, atau tipenya tidak cocok.
     */
    @Override
    public synchronized <T extends HiddenItem> Optional<T> takeDrop(Class<T> type) {
        if (isActive() || !type.isInstance(hiddenItem)) {
            return Optional.empty();
        }
        T item = type.cast(hiddenItem);
        hiddenItem = null;
        return Optional.of(item);
    }

    @Override
    protected void onReset() {
        hiddenItem = initialItem;
    }

    @Override
    public char symbol() {
        return SYMBOL;
    }

    @Override
    public String typeName() {
        return "Destructible Block";
    }
}
