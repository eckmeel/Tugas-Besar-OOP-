package nangorblast.block;

import java.util.Optional;

import nangorblast.common.Position;

public final class BlockFactory {

    private BlockFactory() { }

    public static boolean isBlockSymbol(char symbol) {
        return symbol == IndestructibleBlock.SYMBOL
                || symbol == DestructibleBlock.SYMBOL
                || symbol == ReinforcedBlock.SYMBOL;
    }

    public static Optional<Block> create(char symbol, Position position) {
        return switch (symbol) {
            case IndestructibleBlock.SYMBOL -> Optional.of(new IndestructibleBlock(position));
            case DestructibleBlock.SYMBOL -> Optional.of(new DestructibleBlock(position));
            case ReinforcedBlock.SYMBOL -> Optional.of(new ReinforcedBlock(position));
            default -> Optional.empty();
        };
    }
}
