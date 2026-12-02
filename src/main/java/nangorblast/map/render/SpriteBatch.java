package nangorblast.map.render;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import nangorblast.common.Position;

/**
 * Kumpulan sprite untuk satu frame. Diisi oleh GameWorld dari data modul
 * lain tanpa perlu kelas adapter, berkat method generic
 * {@link #addAll(SpriteLayer, Collection, Function, Function)}:
 * <pre>
 *   SpriteBatch batch = new SpriteBatch()
 *       .addAll(SpriteLayer.ENEMY, enemyController.activeEnemies(), Enemy::getPosition, Enemy::symbol)
 *       .addTiles(SpriteLayer.WARNING, enemyController.warningTiles(), MapSymbols.WARNING)
 *       .add(SpriteLayer.PLAYER, player.getPosition(), MapSymbols.PLAYER);
 * </pre>
 * Hanya menyimpan salinan posisi dan simbol, tidak menyimpan referensi ke
 * entitas, sehingga renderer tidak mungkin mengubah state permainan.
 */
public class SpriteBatch {

    private final List<Sprite> sprites = new ArrayList<>();

    public SpriteBatch add(SpriteLayer layer, Position position, char symbol) {
        if (position != null) {
            sprites.add(new Sprite(position, symbol, layer));
        }
        return this;
    }

    /**
     * Tambahkan banyak entitas sekaligus.
     *
     * @param <T>      tipe entitas, misalnya Enemy atau Bomb
     * @param position cara membaca posisi entitas
     * @param symbol   cara membaca simbol entitas
     */
    public <T> SpriteBatch addAll(SpriteLayer layer, Collection<? extends T> items,
                                  Function<? super T, Position> position,
                                  Function<? super T, Character> symbol) {
        for (T item : items) {
            add(layer, position.apply(item), symbol.apply(item));
        }
        return this;
    }

    /** Beri simbol yang sama ke banyak tile, misalnya area Explosion '*' atau Warning '!'. */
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
