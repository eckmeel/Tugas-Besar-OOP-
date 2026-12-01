package nangorblast.map;

import java.nio.file.Path;
import java.util.function.Function;

import nangorblast.enemy.BossType;

/**
 * Tipe map beserta konfigurasinya: file layout, boss, simbol khusus, dan
 * mekanisme lingkungan.
 *
 * Kelompok kami hanya mengimplementasikan Blue Resort (F07.1 poin 6), jadi
 * enum ini hanya berisi satu tipe. Bentuk enum dipertahankan supaya semua
 * konfigurasi map ada di satu tempat dan tidak tersebar sebagai hardcode.
 */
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

    /** Lokasi file layout, relatif terhadap folder root repository. */
    public Path layoutPath() {
        return layoutPath;
    }

    /** Boss untuk map ini, dipakai {@code EnemySpawner} milik F05. */
    public BossType bossType() {
        return bossType;
    }

    /** Simbol terrain tambahan yang boleh muncul di layout map ini. */
    public boolean allowsSpecialSymbol(char c) {
        return specialSymbols.indexOf(c) >= 0;
    }

    /** Simbol mekanisme yang wajib ada minimal satu (F07.1 poin 4). */
    public String requiredSymbols() {
        return requiredSymbols;
    }

    public MapMechanism createMechanism(MapBlueprint blueprint) {
        return mechanismFactory.apply(blueprint);
    }
}
