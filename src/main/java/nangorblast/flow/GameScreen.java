package nangorblast.flow;

import java.util.List;
import java.util.Optional;

import nangorblast.core.GameManager;
import nangorblast.flow.menu.Menu;

/**
 * Tampilan dan input keyboard permainan.
 *
 * Alur permainan hanya mengenal interface ini, tidak tahu library terminal
 * apa yang dipakai. Implementasi saat ini {@link LanternaScreen}. Kalau nanti
 * mengerjakan bonus GUI, cukup buat implementasi lain tanpa mengubah alur.
 *
 * Semua method draw harus aman dipanggil dari beberapa thread.
 */
public interface GameScreen {

    void open();

    void close();

    /** Tunggu sampai pemain menekan tombol. */
    Key readKey();

    /** Ambil tombol jika ada, tanpa menunggu. */
    Optional<Key> pollKey();

    void drawMenu(Menu<?> menu, String message);

    void drawText(String title, List<String> lines);

    /** Gambar map dan informasi permainan (F09.3 Print Map). */
    void drawGame(GameManager game);

    void drawPause(GameManager game, Menu<?> pauseMenu, String message);

    /** Layar akhir WIN/LOSE beserta skor akhir (F09.4). */
    void drawGameOver(GameManager game);

    /**
     * Layar Map Maker (B03). Default: ditampilkan sebagai teks biasa, layar
     * yang lebih kaya (GUI) boleh menggambar tile-nya sendiri.
     */
    default void drawMapMaker(MapMakerView view) {
        drawText("MAP MAKER", view.asText());
    }
}
