package nangorblast.player;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.function.Predicate;

import nangorblast.common.Direction;
import nangorblast.common.Position;

/**
 * Mencari tile untuk respawn player (F01.2.4). Jika titik spawn sedang
 * ditempati, cari tile kosong terdekat yang dapat dilalui dengan BFS.
 */
public final class SpawnFinder {

    private SpawnFinder() { }

    /**
     * Cari tile kosong terdekat dari titik spawn.
     *
     * @return tile kosong terdekat dari spawn, atau kosong jika tidak ada
     */
    public static Optional<Position> nearestFree(Position spawn,
                                                 Predicate<Position> walkable,
                                                 Predicate<Position> occupied) {
        Queue<Position> queue = new ArrayDeque<>();
        Set<Position> visited = new HashSet<>();
        queue.add(spawn);
        visited.add(spawn);

        while (!queue.isEmpty()) {
            Position p = queue.poll();
            if (walkable.test(p) && !occupied.test(p)) {
                return Optional.of(p);
            }
            for (Direction d : Direction.values()) {
                Position next = p.translate(d);
                if (visited.add(next) && walkable.test(next)) {
                    queue.add(next);
                }
            }
        }
        return Optional.empty();
    }
}