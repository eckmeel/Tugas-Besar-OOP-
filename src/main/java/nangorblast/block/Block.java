package nangorblast.block;

import java.util.Objects;
import java.util.Optional;

import nangorblast.common.Position;

public abstract class Block {

    private final Position position;
    private volatile boolean active = true;

    protected Block(Position position) {
        this.position = Objects.requireNonNull(position, "position");
    }

    protected abstract boolean canBeDestroyedBy(BlastPower power);

    public abstract char symbol();

    public abstract String typeName();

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

    protected void onDestroyed() { }

    public final synchronized void reset() {
        active = true;
        onReset();
    }

    protected void onReset() { }

    public boolean blocksMovement() {
        return active;
    }

    public boolean blocksExplosion() {
        return active;
    }

    public boolean canHoldBomb() {
        return !active;
    }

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
