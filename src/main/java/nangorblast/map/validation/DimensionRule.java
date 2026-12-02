package nangorblast.map.validation;

import nangorblast.map.GameMap;
import nangorblast.map.MapBlueprint;

/** F00.3 poin 1: map berukuran tepat 14 x 10 tile. */
public class DimensionRule implements ValidationRule<MapBlueprint> {

    @Override
    public String name() {
        return "dimensi";
    }

    @Override
    public void check(MapBlueprint map, ValidationReport report) {
        if (map.height() != GameMap.HEIGHT) {
            report.error("Map harus " + GameMap.HEIGHT + " baris, ditemukan " + map.height() + " baris.");
        }
        for (int y = 0; y < map.height(); y++) {
            int len = map.rowLength(y);
            if (len != GameMap.WIDTH) {
                report.error("Baris " + (y + 1) + " berisi " + len + " kolom, seharusnya " + GameMap.WIDTH + ".");
            }
        }
    }

    @Override
    public boolean isCritical() {
        return true;
    }
}
