package nangorblast.explosion;

import java.util.ArrayList;
import java.util.List;

import nangorblast.bomb.Bomb;
import nangorblast.common.Direction;
import nangorblast.common.Position;

/**
 * Menghitung area explosion dari sebuah bomb (F03)
 */
public class ExplosionResolver {

    public Explosion resolve(Bomb bomb, ExplosionContext ctx) {
        List<Position> area = new ArrayList<>();
        List<Position> destroyed = new ArrayList<>();
        area.add(bomb.getPosition());
        for (Direction d : Direction.values()) {
            spread(bomb, d, ctx, area, destroyed);
        }
        return new Explosion(bomb, area, destroyed);
    }

    private void spread(Bomb bomb, Direction d, ExplosionContext ctx,
                        List<Position> area, List<Position> destroyed) {
        Position p = bomb.getPosition();
        for (int step = 1; step <= bomb.getBlastRange(); step++) {
            p = p.translate(d);
            switch (ctx.blastAt(p)) {
                case PASS -> area.add(p);
                case STOP -> {
                    return;
                }
                case DESTRUCTIBLE -> {
                    destroyed.add(p);
                    return;
                }
                case REINFORCED -> {
                    if (bomb.canDestroyReinforced()) {
                        destroyed.add(p);
                    }
                    return;
                }
            }
        }
    }
}