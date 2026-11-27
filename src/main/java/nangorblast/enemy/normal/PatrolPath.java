package nangorblast.enemy.normal;

import java.util.List;

import nangorblast.common.Position;
import nangorblast.enemy.exception.InvalidPatrolPathException;

/**
 * Jalur patrol berupa daftar waypoint yang diulang secara melingkar
 * (w0 -> w1 -> ... -> wn -> w0). Untuk pola bolak-balik, tulis waypoint
 * secara bolak-balik, misal [A, B, A].
 */
public final class PatrolPath {

    private final List<Position> waypoints;
    private int index;

    public PatrolPath(List<Position> waypoints) {
        if (waypoints == null || waypoints.isEmpty()) {
            throw new InvalidPatrolPathException("Jalur patrol minimal punya 1 waypoint");
        }
        this.waypoints = List.copyOf(waypoints);
    }

    public Position current() {
        return waypoints.get(index);
    }

    public void advance() {
        index = (index + 1) % waypoints.size();
    }

    /** Pindahkan target ke waypoint terdekat dari {@code p} (dipakai saat kembali dari CHASE). */
    public void retargetNearest(Position p) {
        int best = 0;
        for (int i = 1; i < waypoints.size(); i++) {
            if (waypoints.get(i).manhattan(p) < waypoints.get(best).manhattan(p)) {
                best = i;
            }
        }
        index = best;
    }

    public List<Position> waypoints() {
        return waypoints;
    }

    public void reset() {
        index = 0;
    }
}
