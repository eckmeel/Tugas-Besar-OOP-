package nangorblast.block;

/**
 * Sesuatu yang bisa disimpan di dalam Destructible Block dan muncul setelah
 * block hancur (F04.2.2 poin 3).
 *
 * Integrasi F06: {@code PowerUpType} milik modul Power-Up cukup meng-implement
 * interface ini. Modul Block tidak bergantung pada kelas Power-Up sehingga
 * tidak ada kelas PowerUp ganda.
 */
public interface HiddenItem {

    /** Simbol legenda F07.2 untuk item ini, misalnya '+', 'f', 's', 'r', 'h'. */
    char symbol();
}
