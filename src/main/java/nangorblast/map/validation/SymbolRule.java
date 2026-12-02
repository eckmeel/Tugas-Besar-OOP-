package nangorblast.map.validation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import nangorblast.block.BlockFactory;
import nangorblast.block.ReinforcedBlock;
import nangorblast.common.Position;
import nangorblast.map.MapBlueprint;
import nangorblast.map.MapCoords;
import nangorblast.map.MapSymbols;
import nangorblast.map.MapTheme;
import nangorblast.map.TileType;

/**
 * Setiap simbol layout harus sesuai legenda F07.2 dan dipakai oleh tipe map
 * ini. Simbol khusus tipe map lain (misalnya 'R' atau 'H' di Blue Resort),
 * simbol yang hanya muncul saat permainan ('*', '!'), dan Gate OPEN di
 * kondisi awal ('g', karena Gate wajib dimulai CLOSED) ditolak.
 */
public class SymbolRule implements ValidationRule<MapBlueprint> {

    private static final String BASE = "#D.X";

    @Override
    public String name() {
        return "simbol";
    }

    @Override
    public void check(MapBlueprint map, ValidationReport report) {
        Map<Character, List<Position>> bad = new LinkedHashMap<>();
        List<String> rows = map.terrain();
        for (int y = 0; y < rows.size(); y++) {
            String row = rows.get(y);
            for (int x = 0; x < row.length(); x++) {
                char c = row.charAt(x);
                if (!allowed(c, map.theme())) {
                    bad.computeIfAbsent(c, k -> new ArrayList<>()).add(new Position(x, y));
                }
            }
        }
        bad.forEach((c, where) -> report.error(reason(c, map.theme()) + " ("
                + (where.size() > 1 ? where.size() + " tile, mis. " : "") + MapCoords.describe(where.get(0)) + ")."));
    }

    private static boolean allowed(char c, MapTheme theme) {
        if (BASE.indexOf(c) >= 0) {
            return true;
        }
        boolean known = BlockFactory.isBlockSymbol(c) || TileType.fromSymbol(c).isPresent();
        return known && theme.allowsSpecialSymbol(c);
    }

    private static String reason(char c, MapTheme theme) {
        if (c == MapSymbols.GATE_OPEN) {
            return "Gate harus dimulai CLOSED ('G'), bukan 'g'";
        }
        if (MapSymbols.RUNTIME_ONLY.indexOf(c) >= 0) {
            return "Simbol '" + c + "' hanya muncul saat permainan";
        }
        if (c == ReinforcedBlock.SYMBOL) {
            return "Reinforced Block (R) bukan bagian " + theme.displayName();
        }
        if ("HIL".indexOf(c) >= 0) {
            return "Simbol '" + c + "' milik tipe map lain";
        }
        if (c == ' ' || c == '\t') {
            return "Terdapat spasi di dalam layout";
        }
        return "Simbol '" + c + "' tidak dikenal legenda";
    }

    @Override
    public boolean isCritical() {
        return true;
    }
}
