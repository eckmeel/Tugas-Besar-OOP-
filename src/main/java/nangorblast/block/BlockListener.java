package nangorblast.block;

/**
 * Observer untuk kejadian Block hancur.
 *
 * Contoh pemakaian: modul Power-Up (F06) mendengarkan event ini untuk
 * memunculkan Power-Up yang tersimpan, atau menjalankan peluang 30% miliknya.
 * Dipanggil dari thread yang memproses Explosion (thread game-loop).
 */
@FunctionalInterface
public interface BlockListener {

    void onBlockDestroyed(Block block);
}
