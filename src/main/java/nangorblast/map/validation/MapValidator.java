package nangorblast.map.validation;

import java.util.List;

import nangorblast.map.MapBlueprint;
import nangorblast.map.exception.InvalidMapException;

public final class MapValidator {

    private static final RuleSet<MapBlueprint> STANDARD = new RuleSet<>(List.of(
            new DimensionRule(),
            new SymbolRule(),
            new CountRule(),
            new ContentRule(),
            new SpawnRule(),
            new ReachabilityRule()));

    private MapValidator() { }

    public static RuleSet<MapBlueprint> standardRules() {
        return STANDARD;
    }

    public static ValidationReport validate(MapBlueprint blueprint) {
        return STANDARD.validate(blueprint);
    }

    public static ValidationReport validateOrThrow(MapBlueprint blueprint) throws InvalidMapException {
        ValidationReport report = validate(blueprint);
        if (!report.isValid()) {
            throw new InvalidMapException(report);
        }
        return report;
    }
}
