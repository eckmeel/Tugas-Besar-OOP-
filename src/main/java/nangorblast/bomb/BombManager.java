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

    public boolean addBomb(Bomb b) {
        if (isBombAt(b.getPosition())) {
            return false;
        }
        bombs.add(b);
        return true;
    }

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

    public void moveKickedBombs(double dt, Predicate<Position> canEnter) {
        for (Bomb b : bombs) {
            if (b.isMoving()) {
                b.slide(dt, p -> !isBombAt(p) && canEnter.test(p));
            }
        }
    }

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

    public void clear() {
        bombs.clear();
        explosions.clear();
    }

    public boolean isBombAt(Position p) {
        for (Bomb b : bombs) {
            if (b.isActive() && b.getPosition().equals(p)) {
                return true;
            }
        }
        return false;
    }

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