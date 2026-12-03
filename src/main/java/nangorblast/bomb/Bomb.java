package nangorblast.bomb;

import java.util.Objects;
import java.util.function.Predicate;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.enemy.DamageSource;
import nangorblast.player.Player;

public abstract class Bomb {

    public static final double KICK_SPEED = 8.0;

    protected final Player owner;
    protected final int blastRange;
    protected double fuseTime;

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

    public boolean tick(double dt) {
        if (!active) {
            return false;
        }
        fuseTime = Math.max(0, fuseTime - dt);
        return isReadyToExplode();
    }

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

    public boolean explode() {
        if (!active) {
            return false;
        }
        active = false;
        return true;
    }

    public void kick(Direction d) {
        if (active) {
            slideDirection = Objects.requireNonNull(d);
            slideProgress = 0;
        }
    }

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