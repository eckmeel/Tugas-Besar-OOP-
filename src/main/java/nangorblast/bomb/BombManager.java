package nangorblast.bomb;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.explosion.Explosion;
import nangorblast.explosion.ExplosionContext;
import nangorblast.explosion.ExplosionResolver;
import nangorblast.player.Player;

/**
 * Mengelola semua bomb dan explosion yang sedang aktif (F02, F03).
 *
 * {@link #update} dan aksi pemasangan dipanggil dari thread
 * game-loop, sedangkan thread enemy-loop ikut membaca {@link #isBombAt} dan
 * {@link #explosionTiles}. Daftar disimpan di CopyOnWriteArrayList agar aman
 * dibaca dari thread lain, dan tidak ada lock yang dipegang saat memanggil
 * ExplosionContext, sehingga tidak bisa deadlock dengan EnemyController.
 */
public class BombManager {

    private final List<Bomb> bombs = new CopyOnWriteArrayList<>();
    private final List<Explosion> explosions = new CopyOnWriteArrayList<>();
    private final ExplosionResolver resolver;

    public BombManager(ExplosionResolver resolver) {
        this.resolver = Objects.requireNonNull(resolver);
    }

    public BombManager() {
        this(new ExplosionResolver());
    }

    // ------------------------------------------------------------------
    // F02.3.1 Pasang bomb dan F02.3.3 Remote Detonate
    // ------------------------------------------------------------------

    /**
     * Pasang bomb jenis terpilih di tile player.
     *
     * @return false jika kapasitas penuh atau tile sudah berisi bomb aktif
     */
    public boolean placeBomb(Player player) {
        Position pos = player.getPosition();
        if (isBombAt(pos) || !player.reserveBomb()) {
            return false;
        }
        Bomb bomb = BombFactory.create(player.getSelectedBombType(), player, pos);
        if (!addBomb(bomb)) {
            player.releaseBomb();
            return false;
        }
        return true;
    }

    /**
     * Tambahkan bomb yang sudah dibuat.
     *
     * @return false jika di tile tersebut sudah ada bomb aktif
     */
    public boolean addBomb(Bomb b) {
        if (isBombAt(b.getPosition())) {
            return false;
        }
        bombs.add(b);
        return true;
    }

    /**
     * Trigger semua Remote Bomb aktif milik {@code owner}. Bomb meledak pada
     * {@link #update} berikutnya.
     *
     * @return false jika tidak ada Remote Bomb aktif
     */
    public boolean detonate(Player owner) {
        boolean any = false;
        for (Bomb b : bombs) {
            if (b.isActive() && b.getOwner() == owner && b.getType() == BombType.REMOTE) {
                b.trigger();
                any = true;
            }
        }
        return any;
    }

    // ------------------------------------------------------------------
    // B02 Bomb Kick
    // ------------------------------------------------------------------

    /**
     * Tendang bomb di tile {@code at} ke arah {@code d}. Bomb hanya ditendang
     * jika tile sesudahnya bisa dimasuki; jika tidak, bomb tetap menghalangi.
     *
     * @return true jika ada bomb yang mulai meluncur
     */
    public boolean kick(Position at, Direction d, Predicate<Position> canEnter) {
        for (Bomb b : bombs) {
            if (b.isActive() && b.getPosition().equals(at)) {
                if (!canEnter.test(at.translate(d))) {
                    return false;
                }
                b.kick(d);
                return true;
            }
        }
        return false;
    }

    /**
     * Gerakkan semua bomb yang sedang meluncur. Bomb lain dianggap
     * penghalang, sehingga dua bomb tidak pernah menempati tile yang sama.
     */
    public void moveKickedBombs(double dt, Predicate<Position> canEnter) {
        for (Bomb b : bombs) {
            if (b.isMoving()) {
                b.slide(dt, p -> !isBombAt(p) && canEnter.test(p));
            }
        }
    }

    // ------------------------------------------------------------------
    // Siklus Bomb & Map Loop (F09.3)
    // ------------------------------------------------------------------

    /** Jalankan satu tick: perbarui explosion, lalu fuse bomb dan ledakannya. */
    public void update(double dt, ExplosionContext ctx) {
        for (Explosion e : explosions) {
            if (e.tick(dt)) {
                explosions.remove(e);
            } else {
                applyDamage(e, ctx);
            }
        }
        for (Bomb b : bombs) {
            if (b.tick(dt)) {
                detonateChain(b, ctx);
            }
        }
    }

    /**
     * Ledakkan {@code first} beserta semua bomb yang ikut terpicu olehnya.
     */
    private void detonateChain(Bomb first, ExplosionContext ctx) {
        Queue<Bomb> queue = new ArrayDeque<>();
        queue.add(first);
        while (!queue.isEmpty()) {
            Bomb bomb = queue.poll();
            if (!bomb.explode()) {
                continue; 
            }
            bombs.remove(bomb);
            bomb.getOwner().releaseBomb();

            Explosion e = resolver.resolve(bomb, ctx);
            explosions.add(e);
            applyDamage(e, ctx);

            for (Bomb other : bombs) {
                if (other.isActive() && e.covers(other.getPosition())) {
                    other.trigger();
                    queue.add(other);
                }
            }
        }
    }

    private void applyDamage(Explosion e, ExplosionContext ctx) {
        ctx.damageEnemies(e.getArea(), e.getSource().getDamageSource(), e.getHitEnemies());
        ctx.damagePlayers(e.getArea(), "Explosion", e.getHitPlayers());
    }

    /** Hapus semua bomb dan explosion (F00.4 Restart). */
    public void clear() {
        bombs.clear();
        explosions.clear();
    }

    // ------------------------------------------------------------------
    // Query untuk map, enemy, dan render
    // ------------------------------------------------------------------

    public boolean isBombAt(Position p) {
        for (Bomb b : bombs) {
            if (b.isActive() && b.getPosition().equals(p)) {
                return true;
            }
        }
        return false;
    }

    /** Semua tile yang sedang terkena explosion, untuk render dan enemy. */
    public Set<Position> explosionTiles() {
        Set<Position> tiles = new HashSet<>();
        for (Explosion e : explosions) {
            tiles.addAll(e.getArea());
        }
        return tiles;
    }

    public List<Bomb> getBombs() {
        return new ArrayList<>(bombs);
    }

    public List<Explosion> getExplosions() {
        return new ArrayList<>(explosions);
    }
}