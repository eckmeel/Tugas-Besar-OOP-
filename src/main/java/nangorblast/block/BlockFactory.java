package nangorblast.block;

import java.util.Optional;

import nangorblast.common.Position;

/**
 * Factory pattern: satu-satunya tempat yang memetakan simbol legenda ke kelas
 * Block konkret. Loader map cukup memanggil {@link #create(char, Position)}
 * tanpa tahu kelas IndestructibleBlock/DestructibleBlock/ReinforcedBlock.
 * Menambah jenis block baru cukup mengubah kelas ini.
 */
public final class BlockFactory {

    private BlockFactory() { }

    /** True jika simbol merupakan block ('#', 'D', 'R'). */
    public static boolean isBlockSymbol(char symbol) {
        return symbol == IndestructibleBlock.SYMBOL
                || symbol == DestructibleBlock.SYMBOL
                || symbol == ReinforcedBlock.SYMBOL;
    }

    /** Block untuk simbol tersebut, atau kosong jika simbol bukan block. */
    public static Optional<Block> create(char symbol, Position position) {
        return switch (symbol) {
            case IndestructibleBlock.SYMBOL -> Optional.of(new IndestructibleBlock(position));
            case DestructibleBlock.SYMBOL -> Optional.of(new DestructibleBlock(position));
            case ReinforcedBlock.SYMBOL -> Optional.of(new ReinforcedBlock(position));
            default -> Optional.empty();
        };
    }
}
