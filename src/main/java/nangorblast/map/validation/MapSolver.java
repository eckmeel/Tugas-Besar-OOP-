package nangorblast.map.validation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.OptionalDouble;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

import nangorblast.block.BlastOutcome;
import nangorblast.block.BlastPower;
import nangorblast.block.BlockFactory;
import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.map.GameMap;
import nangorblast.map.MapBlueprint;
import nangorblast.map.TileType;

public final class MapSolver {
    public static final double ASSUMED_TILES_PER_SECOND = 1.0;

    private static final int W = GameMap.WIDTH;
    private static final int H = GameMap.HEIGHT;

    private enum BombOption {
        NORMAL(1, 3.0, BlastPower.STANDARD),
        PUMPED(3, 4.5, BlastPower.PIERCING);

        final int range;
        final double fuse;
        final BlastPower power;

        BombOption(int range, double fuse, BlastPower power) {
            this.range = range;
            this.fuse = fuse;
            this.power = power;
        }
    }

    private final char[][] cells = new char[H][W];
    private final boolean[][] broken = new boolean[H][W];
    private final Position start;

    public MapSolver(MapBlueprint blueprint) {
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                cells[y][x] = blueprint.terrainAt(new Position(x, y));
            }
        }
        this.start = blueprint.playerSpawns().get(0);
    }

    public SolveResult solve(List<Position> targets, Position exit) {
        List<Position> brokenOrder = new ArrayList<>();
        double fuseWait = 0;
        boolean changed = true;
        while (changed) {
            changed = false;
            boolean[] reach = reachableStates();
            for (int y = 0; y < H; y++) {
                for (int x = 0; x < W; x++) {
                    if (!intactBlock(x, y)) {
                        continue;
                    }
                    Position b = new Position(x, y);
                    BombOption way = breakingOption(b, reach);
                    if (way != null) {
                        broken[y][x] = true;
                        brokenOrder.add(b);
                        fuseWait += way.fuse;
                        changed = true;
                    }
                }
            }
        }
        boolean[] reach = reachableStates();
        Set<Position> reachable = new HashSet<>();
        for (int s = 0; s < reach.length; s++) {
            if (reach[s]) {
                reachable.add(posOf(s));
            }
        }
        List<Position> tour = new ArrayList<>(targets);
        tour.add(exit);
        OptionalDouble estimate = reachable.containsAll(tour)
                ? OptionalDouble.of(tourSeconds(targets, exit) + fuseWait)
                : OptionalDouble.empty();
        return new SolveResult(reachable, brokenOrder, estimate);
    }

    private static boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < W && y < H;
    }

    private boolean intactBlock(int x, int y) {
        return BlockFactory.isBlockSymbol(cells[y][x]) && !broken[y][x];
    }

    private TileType tile(int x, int y) {
        if (BlockFactory.isBlockSymbol(cells[y][x])) {
            return broken[y][x] ? TileType.FLOOR : null;
        }
        return TileType.fromSymbol(cells[y][x]).orElse(null);
    }

    private boolean passable(Position p, boolean gatesOpen) {
        if (!inBounds(p.x(), p.y())) {
            return false;
        }
        TileType t = tile(p.x(), p.y());
        if (t == null) {
            return false;
        }
        return t == TileType.GATE ? gatesOpen : t.isPassableByDefault();
    }

    private boolean stopsBlast(Position p, boolean gatesOpen) {
        if (!inBounds(p.x(), p.y())) {
            return true;
        }
        TileType t = tile(p.x(), p.y());
        return t == null || (t == TileType.GATE && !gatesOpen);
    }

    private boolean isSwitch(Position p) {
        return inBounds(p.x(), p.y()) && tile(p.x(), p.y()) == TileType.SWITCH;
    }

    private double stepSeconds(Position into) {
        TileType t = tile(into.x(), into.y());
        double mult = t == null ? 1.0 : t.speedMultiplier();
        return 1.0 / (ASSUMED_TILES_PER_SECOND * mult);
    }

    private static int state(Position p, boolean open) {
        return (p.y() * W + p.x()) * 2 + (open ? 1 : 0);
    }

    private static Position posOf(int state) {
        int cell = state / 2;
        return new Position(cell % W, cell / W);
    }

    private static boolean openOf(int state) {
        return state % 2 == 1;
    }

    private boolean gatesAfterEntering(Position next, boolean open) {
        return isSwitch(next) ? !open : open;
    }

    private boolean[] reachableStates() {
        boolean[] seen = new boolean[W * H * 2];
        Queue<Integer> queue = new ArrayDeque<>();
        int s0 = state(start, false);
        seen[s0] = true;
        queue.add(s0);
        while (!queue.isEmpty()) {
            int s = queue.poll();
            Position p = posOf(s);
            boolean open = openOf(s);
            for (Direction d : Direction.values()) {
                Position n = p.translate(d);
                if (!passable(n, open)) {
                    continue;
                }
                int ns = state(n, gatesAfterEntering(n, open));
                if (!seen[ns]) {
                    seen[ns] = true;
                    queue.add(ns);
                }
            }
        }
        return seen;
    }

    private BombOption breakingOption(Position b, boolean[] reach) {
        char symbol = cells[b.y()][b.x()];
        for (BombOption option : BombOption.values()) {
            boolean destroys = BlockFactory.create(symbol, b)
                    .map(probe -> probe.receiveBlast(option.power) == BlastOutcome.DESTROYED)
                    .orElse(false);
            if (destroys && canBreakWith(b, option, reach)) {
                return option;
            }
        }
        return null;
    }

    private boolean canBreakWith(Position b, BombOption option, boolean[] reach) {
        for (Direction d : Direction.values()) {
            for (int dist = 1; dist <= option.range; dist++) {
                Position stand = b.translate(d, dist);
                if (!inBounds(stand.x(), stand.y())) {
                    break;
                }
                for (boolean open : new boolean[] {false, true}) {
                    if (reach[state(stand, open)]
                            && clearLine(b, d, dist, open)
                            && canEscape(stand, open, option)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean clearLine(Position b, Direction d, int dist, boolean open) {
        for (int k = 1; k < dist; k++) {
            if (stopsBlast(b.translate(d, k), open)) {
                return false;
            }
        }
        return true;
    }

    private Set<Position> blastArea(Position center, int range, boolean open) {
        Set<Position> area = new LinkedHashSet<>();
        area.add(center);
        for (Direction d : Direction.values()) {
            for (int i = 1; i <= range; i++) {
                Position t = center.translate(d, i);
                if (stopsBlast(t, open)) {
                    break;
                }
                area.add(t);
            }
        }
        return area;
    }

    private boolean canEscape(Position bomb, boolean open, BombOption option) {
        Set<Position> danger = blastArea(bomb, option.range, open);
        double[] best = new double[W * H];
        Arrays.fill(best, Double.MAX_VALUE);
        PriorityQueue<double[]> pq = new PriorityQueue<>((a, c) -> Double.compare(a[0], c[0]));
        int startCell = bomb.y() * W + bomb.x();
        best[startCell] = 0;
        pq.add(new double[] {0, startCell});
        while (!pq.isEmpty()) {
            double[] cur = pq.poll();
            int cell = (int) cur[1];
            if (cur[0] > best[cell]) {
                continue;
            }
            Position p = new Position(cell % W, cell / W);
            if (!danger.contains(p)) {
                return true;
            }
            for (Direction d : Direction.values()) {
                Position n = p.translate(d);
                if (n.equals(bomb) || !passable(n, open) || isSwitch(n)) {
                    continue;
                }
                double t = cur[0] + stepSeconds(n);
                int nc = n.y() * W + n.x();
                if (t <= option.fuse && t < best[nc]) {
                    best[nc] = t;
                    pq.add(new double[] {t, nc});
                }
            }
        }
        return false;
    }

    private double tourSeconds(List<Position> targets, Position exit) {
        List<Position> remaining = new ArrayList<>(targets);
        int current = state(start, false);
        double total = 0;
        while (true) {
            double[] dist = dijkstra(current);
            List<Position> pool = remaining.isEmpty() ? List.of(exit) : remaining;
            Position bestTarget = null;
            int bestState = -1;
            double bestDist = Double.MAX_VALUE;
            for (Position t : pool) {
                for (boolean open : new boolean[] {false, true}) {
                    int s = state(t, open);
                    if (dist[s] < bestDist) {
                        bestDist = dist[s];
                        bestState = s;
                        bestTarget = t;
                    }
                }
            }
            if (bestTarget == null) {
                return Double.POSITIVE_INFINITY;
            }
            total += bestDist;
            current = bestState;
            if (remaining.isEmpty()) {
                return total;
            }
            remaining.remove(bestTarget);
        }
    }

    private double[] dijkstra(int from) {
        double[] dist = new double[W * H * 2];
        Arrays.fill(dist, Double.MAX_VALUE);
        dist[from] = 0;
        PriorityQueue<double[]> pq = new PriorityQueue<>((a, c) -> Double.compare(a[0], c[0]));
        pq.add(new double[] {0, from});
        while (!pq.isEmpty()) {
            double[] cur = pq.poll();
            int s = (int) cur[1];
            if (cur[0] > dist[s]) {
                continue;
            }
            Position p = posOf(s);
            boolean open = openOf(s);
            for (Direction d : Direction.values()) {
                Position n = p.translate(d);
                if (!passable(n, open)) {
                    continue;
                }
                int ns = state(n, gatesAfterEntering(n, open));
                double t = cur[0] + stepSeconds(n);
                if (t < dist[ns]) {
                    dist[ns] = t;
                    pq.add(new double[] {t, ns});
                }
            }
        }
        return dist;
    }
}
