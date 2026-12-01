package nangorblast.map.validation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import nangorblast.block.BlockFactory;
import nangorblast.common.Position;
import nangorblast.map.MapBlueprint;
import nangorblast.map.MapCoords;
import nangorblast.map.TileType;

/**
 * F00.3 poin 4: seluruh titik spawn berada pada tile yang dapat dilalui dan
 * tidak saling menempati.
 *
 * "Dapat dilalui" dicek terhadap terrain di bawah spawn pada kondisi awal:
 * bukan block, bukan Gate (Gate dimulai CLOSED), dan berada di dalam map.
 * Spawn di pintu keluar juga ditolak supaya Player tidak langsung berada di
 * tujuan dan Enemy tidak menghalangi Exit sejak awal.
 */
public class SpawnRule implements ValidationRule<MapBlueprint> {

    @Override
    public String name() {
        return "titik spawn";
    }

    @Override
    public void check(MapBlueprint map, ValidationReport report) {
        List<Map.Entry<String, Position>> spawns = new ArrayList<>();
        map.playerSpawns().forEach(p -> spawns.add(Map.entry("Spawn Player", p)));
        List<Position> enemies = map.enemySpawns();
        for (int i = 0; i < enemies.size(); i++) {
            spawns.add(Map.entry("Spawn Normal Enemy #" + (i + 1), enemies.get(i)));
        }
        map.bossSpawns().forEach(p -> spawns.add(Map.entry("Spawn Boss", p)));

        Map<Position, String> taken = new HashMap<>();
        for (Map.Entry<String, Position> spawn : spawns) {
            String label = spawn.getKey();
            Position p = spawn.getValue();
            checkTile(map, report, label, p);
            String other = taken.putIfAbsent(p, label);
            if (other != null) {
                report.error(other + " dan " + label + " saling menempati " + MapCoords.describe(p) + ".");
            }
        }
    }

    private static void checkTile(MapBlueprint map, ValidationReport report, String label, Position p) {
        char c = map.terrainAt(p);
        String where = MapCoords.describe(p);
        if (c == '\0') {
            report.error(label + " di luar map (" + where + ").");
            return;
        }
        if (BlockFactory.isBlockSymbol(c)) {
            String type = BlockFactory.create(c, p).map(b -> b.typeName()).orElse("block");
            report.error(label + " di atas " + type + " (" + where + ").");
            return;
        }
        Optional<TileType> tile = TileType.fromSymbol(c);
        if (tile.isEmpty()) {
            return; // simbol tak dikenal sudah dilaporkan SymbolRule
        }
        if (!tile.get().isPassableByDefault()) {
            report.error(label + " di Gate CLOSED (" + where + ").");
        } else if (tile.get() == TileType.EXIT) {
            report.error(label + " di pintu keluar (" + where + ").");
        }
    }
}
