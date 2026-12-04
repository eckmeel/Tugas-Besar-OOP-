package nangorblast.block;

import nangorblast.common.Position;

public class IndestructibleBlock extends Block {

    public static final char SYMBOL = '#';

    public IndestructibleBlock(Position position) {
        super(position);
    }

    @Override
    protected boolean canBeDestroyedBy(BlastPower power) {
        return false;
    }

    @Override
    public boolean canHoldBomb() {
        return false;
    }

    @Override
    public char symbol() {
        return SYMBOL;
    }

    @Override
    public String typeName() {
        return "Indestructible Block";
    }
}
