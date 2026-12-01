package nangorblast.enemy;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.function.Predicate;

import nangorblast.common.Direction;
import nangorblast.common.Position;

/** BFS sederhana di grid 4 arah (map hanya 14 x 10, jadi BFS sudah cukup). */
public final class Pathfinder {

    private Pathfinder() { }

    /**
     * Jalur terpendek dari {@code from} ke {@code goal}, tidak termasuk
     * {@code from}, termasuk {@code goal}. List kosong jika tidak ada jalur
     * atau from == goal.
     *
     * @param passable tile perantara yang boleh dilewati; {@code goal}
     *                 cukup {@link EnemyContext#isWalkable}.
     */
    public static List<Position> path(Position from, Position goal, EnemyContext ctx,
                                      Predicate<Position> passable) {
        if (from.equals(goal)) {
            return List.of();
        }
        Map<Position, Position> parent = new HashMap<>();
        Queue<Position> queue = new ArrayDeque<>();
        parent.put(from, from);
        queue.add(from);
        while (!queue.isEmpty()) {
            Position cur = queue.poll();
            for (Direction d : Direction.values()) {
                Position next = cur.translate(d);
                if (parent.containsKey(next) || !ctx.inBounds(next)) {
                    continue;
                }
                boolean ok = next.equals(goal) ? ctx.isWalkable(next) : passable.test(next);
                if (!ok) {
                    continue;
                }
                parent.put(next, cur);
                if (next.equals(goal)) {
                    return backtrack(parent, from, goal);
                }
                queue.add(next);
            }
        }
        return List.of();
    }

    /** Arah langkah pertama menuju goal, atau kosong jika tidak terjangkau. */
    public static Optional<Direction> nextStep(Position from, Position goal, EnemyContext ctx,
                                               Predicate<Position> passable) {
        List<Position> p = path(from, goal, ctx, passable);
        if (p.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(Direction.towards(from, p.get(0), Direction.DOWN));
    }

    private static List<Position> backtrack(Map<Position, Position> parent, Position from, Position goal) {
        List<Position> out = new ArrayList<>();
        Position cur = goal;
        while (!cur.equals(from)) {
            out.add(cur);
            cur = parent.get(cur);
        }
        Collections.reverse(out);
        return out;
    }
}
