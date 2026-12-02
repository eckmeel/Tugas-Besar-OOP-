package nangorblast.map.validation;

import java.util.List;
import java.util.OptionalDouble;
import java.util.Set;

import nangorblast.common.Position;

/**
 * Hasil {@link MapSolver}.
 *
 * @param reachable         tile yang bisa dicapai Player setelah semua block
 *                          yang bisa dihancurkan dihancurkan
 * @param brokenBlocks      block yang dapat dihancurkan Player dari area
 *                          yang terjangkau, sesuai urutan ditemukan
 * @param estimatedSeconds  perkiraan waktu minimum menyelesaikan map, kosong
 *                          jika ada target yang tidak terjangkau
 */
public record SolveResult(Set<Position> reachable, List<Position> brokenBlocks, OptionalDouble estimatedSeconds) {

    public SolveResult {
        reachable = Set.copyOf(reachable);
        brokenBlocks = List.copyOf(brokenBlocks);
    }

    public boolean canReach(Position p) {
        return reachable.contains(p);
    }
}
