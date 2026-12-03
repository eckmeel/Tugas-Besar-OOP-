package nangorblast.explosion;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import nangorblast.bomb.Bomb;
import nangorblast.common.Position;
import nangorblast.enemy.Enemy;
import nangorblast.player.Player;

/**
 * Explosion hasil satu bomb (F03).
 *
 * Player yang masuk ke area selama explosion masih aktif tetap terkena,
 * tetapi hanya sekali per explosion. Pada Local Multiplayer (B04) setiap
 * player dicatat sendiri-sendiri, jadi kedua player bisa terkena.
 */
public class Explosion {

    public static final double DURATION = 0.5;

    private final Position center;
    private final int blastRange;
    private final List<Position> area;
    private final Set<Position> areaLookup;
    private final List<Position> destroyedBlocks;
    private final Player owner;
    private final Bomb source;

    private double duration = DURATION;
    private final Set<Player> hitPlayers = new HashSet<>();
    private final Set<Enemy> hitEnemies = new HashSet<>();

    public Explosion(Bomb source, List<Position> area, List<Position> destroyedBlocks) {
        this.source = source;
        this.owner = source.getOwner();
        this.center = source.getPosition();
        this.blastRange = source.getBlastRange();
        this.area = List.copyOf(area);
        this.areaLookup = Set.copyOf(area);
        this.destroyedBlocks = List.copyOf(destroyedBlocks);
    }

    /**
     * Kurangi sisa durasi sebanyak {@code dt} detik.
     *
     * @return true jika explosion sudah selesai dan boleh dihapus
     */
    public boolean tick(double dt) {
        duration = Math.max(0, duration - dt);
        return !isActive();
    }

    /** True selama explosion masih berlangsung. */
    public boolean isActive() {
        return duration > 0;
    }

    /** True jika tile {@code p} termasuk area explosion. */
    public boolean covers(Position p) {
        return areaLookup.contains(p);
    }

    /** Player yang sudah terkena explosion ini (diisi oleh ExplosionContext). */
    public Set<Player> getHitPlayers() {
        return hitPlayers;
    }

    public boolean hasHitPlayer() {
        return !hitPlayers.isEmpty();
    }

    public Set<Enemy> getHitEnemies() {
        return hitEnemies;
    }

    public Position getCenter() { return center; }

    public int getBlastRange() { return blastRange; }

    public List<Position> getArea() { return area; }

    public List<Position> getDestroyedBlocks() { return destroyedBlocks; }

    public Player getOwner() { return owner; }

    public Bomb getSource() { return source; }

    public double getDuration() { return duration; }

    @Override
    public String toString() {
        return "Explosion@" + center + "[tiles=" + area.size() + ", left=" + String.format("%.2f", duration) + "]";
    }
}