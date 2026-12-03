package nangorblast.enemy.boss;

import java.util.List;

import nangorblast.common.Position;
import nangorblast.enemy.EnemyContext;

final class BossMoves {

    private BossMoves() { }

    static void follow(Boss boss, EnemyContext ctx, List<Position> path, double progress) {
        if (path.isEmpty()) {
            return;
        }
        int targetIdx = Math.min(path.size() - 1, (int) Math.floor(progress * path.size()));
        for (int i = 0; i <= targetIdx; i++) {
            Position p = path.get(i);
            Position cur = boss.getPosition();
            if (p.equals(cur)) {
                continue;
            }
            int idxCur = path.indexOf(cur);
            if (idxCur >= i) {
                continue; 
            }
            if (cur.manhattan(p) != 1 || !boss.tryMoveTo(p, ctx)) {
                return; 
            }
        }
    }
}
