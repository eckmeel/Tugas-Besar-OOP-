package nangorblast.map.validation;

import nangorblast.block.DestructibleBlock;
import nangorblast.block.IndestructibleBlock;
import nangorblast.map.MapBlueprint;

/**
 * F07.1 poin 3-4: map punya Indestructible dan Destructible Block, serta
 * tile mekanisme lingkungan khas tipe map (Blue Resort: W, S, G).
 */
public class ContentRule implements ValidationRule<MapBlueprint> {

    @Override
    public String name() {
        return "isi map";
    }

    @Override
    public void check(MapBlueprint map, ValidationReport report) {
        require(map, report, IndestructibleBlock.SYMBOL, "Indestructible Block");
        require(map, report, DestructibleBlock.SYMBOL, "Destructible Block");
        for (char c : map.theme().requiredSymbols().toCharArray()) {
            require(map, report, c, label(c));
        }
    }

    private static void require(MapBlueprint map, ValidationReport report, char symbol, String label) {
        if (map.positionsOf(symbol).isEmpty()) {
            report.error("Map " + map.theme().displayName() + " wajib punya " + label + " (" + symbol + ").");
        }
    }

    private static String label(char c) {
        return switch (c) {
            case 'W' -> "Water Tile";
            case 'S' -> "Switch";
            case 'G' -> "Gate";
            default -> "tile '" + c + "'";
        };
    }
}
