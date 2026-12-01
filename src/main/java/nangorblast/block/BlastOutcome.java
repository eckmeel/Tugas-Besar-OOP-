package nangorblast.block;

/**
 * Hasil ketika satu tile terkena penyebaran Explosion.
 *
 * Dipakai modul Explosion (F03) untuk memutuskan apakah ledakan berlanjut
 * ke tile berikutnya dan apakah tile ini ikut menjadi area ledakan.
 * Sesuai F03.2 poin 7, 9, dan 11: tile yang berisi Block, baik hancur
 * maupun tidak, TIDAK menjadi bagian area Explosion dan penyebaran berhenti
 * di sana.
 */
public enum BlastOutcome {

    /** Tile kosong/bisa ditembus: ikut area ledakan dan penyebaran berlanjut. */
    PASS(true, false),

    /** Tile menahan ledakan tanpa hancur (Indestructible, Reinforced oleh bomb biasa, Gate CLOSED, luar map). */
    STOPPED(false, true),

    /** Block hancur oleh ledakan ini. Tile tidak ikut area dan penyebaran berhenti. */
    DESTROYED(false, true);

    private final boolean partOfExplosion;
    private final boolean stopsSpread;

    BlastOutcome(boolean partOfExplosion, boolean stopsSpread) {
        this.partOfExplosion = partOfExplosion;
        this.stopsSpread = stopsSpread;
    }

    /** True jika tile ini ditandai sebagai area Explosion ('*'). */
    public boolean isPartOfExplosion() {
        return partOfExplosion;
    }

    /** True jika penyebaran ke arah ini harus berhenti. */
    public boolean stopsSpread() {
        return stopsSpread;
    }
}
