package nangorblast.map.validation;

import java.util.ArrayList;
import java.util.List;

import nangorblast.common.Position;
import nangorblast.core.GameConfig;
import nangorblast.map.MapBlueprint;
import nangorblast.map.MapCoords;
import nangorblast.map.TileType;

/**
 * F00.3 poin 5-6 dan F07.1 poin 7: Player punya jalur ke area Boss, ke
 * seluruh Normal Enemy (harus dikalahkan untuk WIN), dan ke pintu keluar,
 * dengan memperhitungkan block dan mekanisme lingkungan. Perkiraan waktu
 * minimum juga harus di bawah batas waktu permainan.
 *
 * Pencarian jalur dikerjakan {@link MapSolver}.
 */
public class ReachabilityRule implements ValidationRule<MapBlueprint> {

    @Override
    public String name() {
        return "jalur penyelesaian";
    }

    @Override
    public void check(MapBlueprint map, ValidationReport report) {
        if (map.playerSpawns().size() != 1 || map.bossSpawns().size() != 1) {
            return; // sudah dilaporkan CountRule
        }
        Position boss = map.bossSpawns().get(0);
        List<Position> exits = map.positionsOf(TileType.EXIT.symbol());
        if (exits.size() != 1) {
            return;
        }
        Position exit = exits.get(0);
        List<Position> targets = new ArrayList<>(map.enemySpawns());
        targets.add(boss);

        SolveResult result = new MapSolver(map).solve(targets, exit);

        if (!result.canReach(boss)) {
            report.error("Tidak ada jalur Player ke area Boss (" + MapCoords.describe(boss) + ").");
        }
        if (!result.canReach(exit)) {
            report.error("Tidak ada jalur Player ke pintu keluar (" + MapCoords.describe(exit) + ").");
        }
        List<Position> enemies = map.enemySpawns();
        for (int i = 0; i < enemies.size(); i++) {
            if (!result.canReach(enemies.get(i))) {
                report.error("Normal Enemy #" + (i + 1) + " (" + MapCoords.describe(enemies.get(i))
                        + ") tidak terjangkau Player.");
            }
        }
        report.note("Block yang perlu/bisa dihancurkan Player: " + result.brokenBlocks().size());
        result.estimatedSeconds().ifPresent(sec -> {
            report.note(String.format("Perkiraan waktu jalan minimum: %.1f detik (asumsi %.1f tile/detik)",
                    sec, MapSolver.ASSUMED_TILES_PER_SECOND));
            if (sec > GameConfig.INITIAL_TIME_SECONDS) {
                report.error(String.format("Perkiraan waktu minimum %.0f detik melebihi batas %d detik.",
                        sec, GameConfig.INITIAL_TIME_SECONDS));
            }
        });
    }
}
