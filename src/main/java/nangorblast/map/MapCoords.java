package nangorblast.map;

import nangorblast.common.Position;

public final class MapCoords {

    private MapCoords() { }

    public static String describe(Position p) {
        return "kolom " + (p.x() + 1) + " baris " + (p.y() + 1);
    }
}
