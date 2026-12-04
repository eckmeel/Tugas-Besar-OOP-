package nangorblast.map.render;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import nangorblast.common.Position;

public class SpriteBatch {

    private final List<Sprite> sprites = new ArrayList<>();

    public SpriteBatch add(SpriteLayer layer, Position position, char symbol) {
        if (position != null) {
            sprites.add(new Sprite(position, symbol, layer));
        }
        return this;
    }
    public <T> SpriteBatch addAll(SpriteLayer layer, Collection<? extends T> items,
                                  Function<? super T, Position> position,
                                  Function<? super T, Character> symbol) {
        for (T item : items) {
            add(layer, position.apply(item), symbol.apply(item));
        }
        return this;
    }

    public SpriteBatch addTiles(SpriteLayer layer, Collection<Position> tiles, char symbol) {
        for (Position p : tiles) {
            add(layer, p, symbol);
        }
        return this;
    }

    public List<Sprite> sprites() {
        return Collections.unmodifiableList(sprites);
    }
}
