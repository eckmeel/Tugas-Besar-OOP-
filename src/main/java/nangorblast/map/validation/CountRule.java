package nangorblast.map.validation;

import nangorblast.map.MapBlueprint;
import nangorblast.map.TileType;

public class CountRule implements ValidationRule<MapBlueprint> {

    public static final int PLAYER_COUNT = 1;
    public static final int NORMAL_ENEMY_COUNT = 5;
    public static final int BOSS_COUNT = 1;
    public static final int EXIT_COUNT = 1;

    @Override
    public String name() {
        return "jumlah";
    }

    @Override
    public void check(MapBlueprint map, ValidationReport report) {
        expect(report, "spawn Player (P)", PLAYER_COUNT, map.playerSpawns().size());
        expect(report, "spawn Normal Enemy (E)", NORMAL_ENEMY_COUNT, map.enemySpawns().size());
        expect(report, "spawn Boss (B)", BOSS_COUNT, map.bossSpawns().size());
        expect(report, "pintu keluar (X)", EXIT_COUNT, map.positionsOf(TileType.EXIT.symbol()).size());
    }

    private static void expect(ValidationReport report, String what, int expected, int actual) {
        if (expected != actual) {
            report.error("Harus ada tepat " + expected + " " + what + ", ditemukan " + actual + ".");
        }
    }

    @Override
    public boolean isCritical() {
        return true;
    }
}
