package nangorblast.map.validation;

/**
 * Satu aturan validasi terhadap objek bertipe {@code T}.
 *
 * Setiap ketentuan F00.3 menjadi satu kelas aturan (Single Responsibility).
 * Menambah ketentuan baru cukup membuat aturan baru lalu mendaftarkannya ke
 * {@link RuleSet}, tanpa mengubah aturan lain (Open/Closed).
 *
 * @param <T> tipe objek yang divalidasi
 */
public interface ValidationRule<T> {

    /** Nama singkat aturan, untuk log. */
    String name();

    /** Periksa {@code target}, tulis kesalahan ke {@code report}. */
    void check(T target, ValidationReport report);

    /**
     * Aturan kritis menghentikan aturan berikutnya jika gagal, karena aturan
     * berikutnya bergantung padanya (misalnya ukuran map salah sehingga
     * pencarian jalur tidak masuk akal).
     */
    default boolean isCritical() {
        return false;
    }
}
