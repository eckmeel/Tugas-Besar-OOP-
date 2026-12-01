package nangorblast.block;

import nangorblast.common.Position;

/**
 * Indestructible Block '#' (F04.2.1): tidak dapat dihancurkan, menghalangi
 * pergerakan, menghentikan Explosion, dan tidak dapat ditempati bomb.
 */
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
