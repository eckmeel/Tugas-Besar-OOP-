package nangorblast.map.editor;

import java.util.Arrays;
import java.util.List;

import nangorblast.map.MapSymbols;
import nangorblast.map.MapTheme;
import nangorblast.map.TileType;

/** Isi yang bisa dipasang di Map Maker (B03), memakai simbol legenda F07.2. */
public enum Brush {
    FLOOR(TileType.FLOOR.symbol(), "Lantai", false, false),
    WALL('#', "Indestructible Block", false, false),
    CRATE('D', "Destructible Block", false, false),
    WATER(TileType.WATER.symbol(), "Water Tile", false, true),
    SWITCH(TileType.SWITCH.symbol(), "Switch", false, true),
    GATE(TileType.GATE.symbol(), "Gate", false, true),
    EXIT(TileType.EXIT.symbol(), "Pintu keluar", true, false),
    PLAYER(MapSymbols.PLAYER, "Spawn Player", true, false),
    ENEMY(MapSymbols.NORMAL_ENEMY, "Spawn Normal Enemy", false, false),
    BOSS(MapSymbols.BOSS, "Spawn Boss", true, false),
    BOMB_UP(MapSymbols.POWER_UP_BOMB_UP, "Power-Up Bomb Up", false, false),
    FIRE_UP(MapSymbols.POWER_UP_FIRE_UP, "Power-Up Fire Up", false, false),
    SPEED_UP(MapSymbols.POWER_UP_SPEED_UP, "Power-Up Speed Up", false, false),
    REMOTE(MapSymbols.POWER_UP_REMOTE, "Power-Up Remote Detonator", false, false),
    HEART(MapSymbols.POWER_UP_HEART, "Power-Up Heart", false, false);

    private final char symbol;
    private final String label;
    private final boolean unique;
    private final boolean themeSpecific;

    Brush(char symbol, String label, boolean unique, boolean themeSpecific) {
        this.symbol = symbol;
        this.label = label;
        this.unique = unique;
        this.themeSpecific = themeSpecific;
    }

    /** Brush yang boleh dipakai pada tipe map tersebut. */
    public static List<Brush> paletteFor(MapTheme theme) {
        return Arrays.stream(values())
                .filter(b -> !b.themeSpecific || theme.allowsSpecialSymbol(b.symbol))
                .toList();
    }

    public char symbol() {
        return symbol;
    }

    public String label() {
        return label;
    }

    /** True jika map hanya boleh punya tepat satu (F00.3 poin 2). */
    public boolean isUnique() {
        return unique;
    }
}
