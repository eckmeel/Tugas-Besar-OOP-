package nangorblast.map.render;

import java.util.Objects;

import nangorblast.common.Position;

/** Satu simbol yang digambar di atas map pada posisi dan lapisan tertentu. */
public record Sprite(Position position, char symbol, SpriteLayer layer) {

    public Sprite {
        Objects.requireNonNull(position, "position");
        Objects.requireNonNull(layer, "layer");
    }
}
