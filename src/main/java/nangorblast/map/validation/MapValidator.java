package nangorblast.map.validation;

import java.util.List;

import nangorblast.map.MapBlueprint;
import nangorblast.map.exception.InvalidMapException;

/**
 * Validasi Map F00.3. Urutan aturan penting: aturan kritis di depan
 * (dimensi, simbol, jumlah) menjamin aturan di belakang bekerja pada data
 * yang masuk akal.
 *
 * Dipanggil oleh {@code MapLoader.load(...)}, yang dipanggil
 * {@code GameWorld.initialize()}. Jika gagal, {@link InvalidMapException}
 * dibungkus menjadi {@code GameInitException} sehingga {@code GameApp}
 * menampilkan pesan kesalahan dan permainan tidak dimulai.
 */
public final class MapValidator {

    private static final RuleSet<MapBlueprint> STANDARD = new RuleSet<>(List.of(
            new DimensionRule(),
            new SymbolRule(),
            new CountRule(),
            new ContentRule(),
            new SpawnRule(),
            new ReachabilityRule()));

    private MapValidator() { }

    /** Aturan standar F00.3, bisa dipakai ulang atau dicek satu per satu. */
    public static RuleSet<MapBlueprint> standardRules() {
        return STANDARD;
    }

    public static ValidationReport validate(MapBlueprint blueprint) {
        return STANDARD.validate(blueprint);
    }

    /** @throws InvalidMapException berisi seluruh kesalahan jika map tidak valid */
    public static ValidationReport validateOrThrow(MapBlueprint blueprint) throws InvalidMapException {
        ValidationReport report = validate(blueprint);
        if (!report.isValid()) {
            throw new InvalidMapException(report);
        }
        return report;
    }
}
