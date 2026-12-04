package nangorblast.enemy.boss;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.enemy.EnemyContext;

public final class AttackShapes {

    public static final int UNLIMITED = Integer.MAX_VALUE;

    private AttackShapes() { }

    static boolean open(Position p, EnemyContext ctx) {
        return ctx.inBounds(p) && !ctx.isSolid(p);
    }

    public static List<Position> line(Position from, Direction d, int length, EnemyContext ctx) {
        List<Position> out = new ArrayList<>();
        Position cur = from;
        for (int i = 0; i < length; i++) {
            cur = cur.translate(d);
            if (!open(cur, ctx)) {
                break;
            }
            out.add(cur);
        }
        return out;
    }

    public static Set<Position> around(Position center, int radius, EnemyContext ctx) {
        Set<Position> out = square(center, radius, ctx);
        out.remove(center);
        return out;
    }

    public static Set<Position> square(Position center, int radius, EnemyContext ctx) {
        Set<Position> out = new LinkedHashSet<>();
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                Position p = center.offset(dx, dy);
                if (open(p, ctx)) {
                    out.add(p);
                }
            }
        }
        return out;
    }

    public static Set<Position> front(Position origin, Direction d, int depth, int halfWidth, EnemyContext ctx) {
        Set<Position> out = new LinkedHashSet<>();
        Direction side = d.clockwise();
        for (int i = 1; i <= depth; i++) {
            Position base = origin.translate(d, i);
            for (int w = -halfWidth; w <= halfWidth; w++) {
                Position p = base.translate(side, w);
                if (open(p, ctx)) {
                    out.add(p);
                }
            }
        }
        return out;
    }

    public static Set<Position> lines(Position through, boolean horizontal, int count, EnemyContext ctx) {
        Set<Position> out = new LinkedHashSet<>();
        int limit = horizontal ? ctx.height() : ctx.width();
        int base = horizontal ? through.y() : through.x();
        List<Integer> indices = new ArrayList<>();
        indices.add(base);
        if (count >= 2) {
            indices.add(base + 1 < limit - 1 ? base + 1 : base - 1);
        }
        for (int idx : indices) {
            int len = horizontal ? ctx.width() : ctx.height();
            for (int k = 0; k < len; k++) {
                Position p = horizontal ? new Position(k, idx) : new Position(idx, k);
                if (open(p, ctx)) {
                    out.add(p);
                }
            }
        }
        return out;
    }

    public static Set<Position> plus(Position center, EnemyContext ctx) {
        Set<Position> out = new LinkedHashSet<>();
        if (open(center, ctx)) {
            out.add(center);
        }
        for (Direction d : Direction.values()) {
            out.addAll(line(center, d, UNLIMITED, ctx));
        }
        return out;
    }
}
