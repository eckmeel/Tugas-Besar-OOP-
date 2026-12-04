package nangorblast.map;

import java.nio.file.Path;
import java.util.function.Function;

import nangorblast.enemy.BossType;
public enum MapTheme {

    BLUE_RESORT("Blue Resort",
            Path.of("config", "maps", "blue-resort.txt"),
            BossType.LEVIATHAN,
            "WSG",
            "WSG",
            blueprint -> new BlueResortMechanism(blueprint.positionsOf(TileType.GATE.symbol())));

    private final String displayName;
    private final Path layoutPath;
    private final BossType bossType;
    private final String specialSymbols;
    private final String requiredSymbols;
    private final Function<MapBlueprint, MapMechanism> mechanismFactory;

    MapTheme(String displayName, Path layoutPath, BossType bossType, String specialSymbols,
             String requiredSymbols, Function<MapBlueprint, MapMechanism> mechanismFactory) {
        this.displayName = displayName;
        this.layoutPath = layoutPath;
        this.bossType = bossType;
        this.specialSymbols = specialSymbols;
        this.requiredSymbols = requiredSymbols;
        this.mechanismFactory = mechanismFactory;
    }

    public String displayName() {
        return displayName;
    }

    public Path layoutPath() {
        return layoutPath;
    }

    public BossType bossType() {
        return bossType;
    }

    public boolean allowsSpecialSymbol(char c) {
        return specialSymbols.indexOf(c) >= 0;
    }

    public String requiredSymbols() {
        return requiredSymbols;
    }

    public MapMechanism createMechanism(MapBlueprint blueprint) {
        return mechanismFactory.apply(blueprint);
    }
}
