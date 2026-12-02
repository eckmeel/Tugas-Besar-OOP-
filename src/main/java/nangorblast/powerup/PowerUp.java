package nangorblast.powerup;

import java.util.Objects;

import nangorblast.common.Position;
import nangorblast.player.Player;

public abstract class PowerUp {

    private final Position position;
    private volatile boolean active = true;

    protected PowerUp(Position position) {
        this.position = Objects.requireNonNull(position);
    }

    /**
     * @return false jika Power-Up sudah diambil sebelumnya
     */
    public synchronized boolean collect(Player player) {
        if (!active) {
            return false;
        }
        active = false;
        apply(player);
        return true;
    }

    public abstract void apply(Player p);

    public abstract char getSymbol();

    public abstract PowerUpType getType();

    public Position getPosition() { return position; }

    public boolean isActive() { return active; }

    @Override
    public String toString() {
        return getType().label() + "@" + position + (active ? "" : "[TAKEN]");
    }
}