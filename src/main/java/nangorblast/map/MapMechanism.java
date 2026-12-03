package nangorblast.map;

import java.util.List;

import nangorblast.common.Position;

public interface MapMechanism {

    String name();

    default boolean isPassable(Position p, TileType tile) {
        return tile.isPassableByDefault();
    }

    default boolean stopsExplosion(Position p, TileType tile) {
        return tile == TileType.GATE;
    }

    default char symbolAt(Position p, TileType tile) {
        return tile.symbol();
    }

    default void onPlayerEnter(Position p, TileType tile) { }

    default void update(double dt, TileOccupancy occupancy) { }

    void reset();

    default List<String> statusLines() {
        return List.of();
    }
}
