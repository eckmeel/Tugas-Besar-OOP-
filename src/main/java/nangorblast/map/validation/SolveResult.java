package nangorblast.map.validation;

import java.util.List;
import java.util.OptionalDouble;
import java.util.Set;

import nangorblast.common.Position;

public record SolveResult(Set<Position> reachable, List<Position> brokenBlocks, OptionalDouble estimatedSeconds) {

    public SolveResult {
        reachable = Set.copyOf(reachable);
        brokenBlocks = List.copyOf(brokenBlocks);
    }

    public boolean canReach(Position p) {
        return reachable.contains(p);
    }
}
