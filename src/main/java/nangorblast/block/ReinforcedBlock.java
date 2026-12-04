package nangorblast.block;

import nangorblast.common.Position;

public class ReinforcedBlock extends Block {

    public static final char SYMBOL = 'R';

    public ReinforcedBlock(Position position) {
        super(position);
    }

    @Override
    protected boolean canBeDestroyedBy(BlastPower power) {
        return power.breaksReinforced();
    }

    @Override
    public char symbol() {
        return SYMBOL;
    }

    @Override
    public String typeName() {
        return "Reinforced Block";
    }
}
