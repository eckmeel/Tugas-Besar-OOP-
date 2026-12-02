package nangorblast.block;

import nangorblast.common.Position;

/**
 * Reinforced Block 'R' (F04.2.3): hanya hancur oleh Pumped Bomb, yaitu
 * ledakan dengan {@link BlastPower#breaksReinforced()} = true. Ledakan
 * Normal/Remote Bomb tetap berhenti di block ini tanpa menghancurkannya.
 *
 * Dipakai pada Green Garden. Kelompok kami memakai Blue Resort, tetapi
 * jenis block ini tetap disediakan karena termasuk F04 dan loader map
 * mengenali simbol 'R'.
 */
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
