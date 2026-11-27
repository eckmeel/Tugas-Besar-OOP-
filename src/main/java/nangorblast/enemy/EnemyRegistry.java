package nangorblast.enemy;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import nangorblast.common.Position;

/**
 * Koleksi enemy yang aman diakses beberapa thread (Generics + Collections).
 * CopyOnWriteArrayList dipilih karena iterasi (tiap tick & render) jauh lebih
 * sering dibanding penambahan / penghapusan enemy.
 *
 * @param <T> jenis enemy yang disimpan
 */
public class EnemyRegistry<T extends Enemy> implements Iterable<T> {

    private final List<T> items = new CopyOnWriteArrayList<>();

    public void add(T enemy) {
        items.add(enemy);
    }

    public void addAll(Collection<? extends T> enemies) {
        items.addAll(enemies);
    }

    public boolean remove(T enemy) {
        return items.remove(enemy);
    }

    public void clear() {
        items.clear();
    }

    public List<T> all() {
        return List.copyOf(items);
    }

    public List<T> active() {
        return items.stream().filter(Enemy::isActive).toList();
    }

    /** Ambil enemy aktif dengan tipe tertentu, misal {@code ofType(Boss.class)}. */
    public <U extends T> List<U> ofType(Class<U> type) {
        return items.stream()
                .filter(Enemy::isActive)
                .filter(type::isInstance)
                .map(type::cast)
                .toList();
    }

    public Optional<T> findAt(Position p) {
        return items.stream()
                .filter(e -> e.isActive() && e.getPosition().equals(p))
                .findFirst();
    }

    public boolean isOccupied(Position p, Enemy except) {
        for (T e : items) {
            if (e != except && e.isActive() && e.getPosition().equals(p)) {
                return true;
            }
        }
        return false;
    }

    public int activeCount() {
        int n = 0;
        for (T e : items) {
            if (e.isActive()) {
                n++;
            }
        }
        return n;
    }

    public int size() {
        return items.size();
    }

    @Override
    public Iterator<T> iterator() {
        return items.iterator();
    }
}
