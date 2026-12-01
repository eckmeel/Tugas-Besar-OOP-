package nangorblast.block;

/**
 * Kekuatan ledakan yang mengenai sebuah Block (F04, F03.2 poin 10-11).
 *
 * Block tidak perlu tahu kelas Bomb atau Explosion milik F02/F03. Cukup
 * ditanya: apakah ledakan ini bisa menghancurkan Reinforced Block? Hanya
 * Pumped Bomb yang bisa.
 *
 * Integrasi F02: enum {@code BombType} cukup meng-implement interface ini,
 * misalnya {@code PUMPED} mengembalikan true dan {@code NORMAL}/{@code REMOTE}
 * mengembalikan false. Explosion lalu meneruskan jenis bomb-nya ke
 * {@code GameMap.blastAt(position, bombType)}.
 */
@FunctionalInterface
public interface BlastPower {

    /** Ledakan biasa (Normal Bomb, Remote Bomb). */
    BlastPower STANDARD = () -> false;

    /** Ledakan yang bisa menghancurkan Reinforced Block (Pumped Bomb). */
    BlastPower PIERCING = () -> true;

    /** True jika ledakan ini dapat menghancurkan Reinforced Block. */
    boolean breaksReinforced();
}
