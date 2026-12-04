package nangorblast.map;

import nangorblast.common.Position;

@FunctionalInterface
public interface TileOccupancy {
    TileOccupancy NONE = p -> false;

    boolean isOccupied(Position p);
}
