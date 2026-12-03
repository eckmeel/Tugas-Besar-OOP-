package nangorblast.block;

import java.util.Objects;
import java.util.Optional;

import nangorblast.common.Position;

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

    public synchronized void hide(HiddenItem item) {
        Objects.requireNonNull(item, "item");
        if (!isActive()) {
            throw new IllegalStateException("Tidak bisa menitipkan item pada block yang sudah hancur: " + this);
        }
        initialItem = item;
        hiddenItem = item;
    }

    public synchronized Optional<HiddenItem> peekHiddenItem() {
        return Optional.ofNullable(hiddenItem);
    }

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
