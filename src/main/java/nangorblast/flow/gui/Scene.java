package nangorblast.flow.gui;

import java.util.List;

import nangorblast.flow.MapMakerView;

/**
 * Salinan (snapshot) apa yang harus digambar di layar.
 *
 * Method draw di {@link SwingScreen} dipanggil dari thread game-loop dan
 * input, sedangkan Swing menggambar di thread EDT. Supaya aman, thread
 * pemanggil cukup membuat objek Scene yang immutable, lalu EDT hanya
 * membacanya. Tidak ada state game yang dibaca langsung dari EDT.
 */
sealed interface Scene {

    /** Satu pilihan menu, misalnya tombol '1' dengan teks "Start Game". */
    record Option(char key, String label) { }

    /**
     * Informasi di bagian atas layar permainan (F08, F02.3). {@code lives}
     * dan {@code bombs} berisi satu elemen per pemain (dua pada B04).
     */
    record Hud(List<Integer> lives, int score, int secondsLeft, List<String> bombs,
               int bossHp, int bossMax, boolean bossWeak) {
        public Hud {
            lives = List.copyOf(lives);
            bombs = List.copyOf(bombs);
        }

        boolean coop() {
            return lives.size() > 1;
        }
    }

    /** Menu utama (F09.1). */
    record MenuScene(String title, List<Option> options, String message) implements Scene { }

    /** Layar teks, misalnya How to Play. */
    record TextScene(String title, List<String> lines) implements Scene { }

    /** Layar permainan: HUD dan map 14 x 10 (F09.3 Print Map). */
    record PlayScene(Hud hud, List<String> map) implements Scene { }

    /** Layar permainan yang dijeda dengan menu pause di atasnya (F09.5). */
    record PauseScene(PlayScene play, String title, List<Option> options, String message) implements Scene { }

    /** Map Maker (B03). */
    record EditorScene(MapMakerView view) implements Scene { }

    /** Layar akhir WIN/LOSE beserta skor akhir (F09.4). */
    record GameOverScene(boolean win, int finalScore, int winBonus, String reason, int best, boolean newRecord)
            implements Scene { }
}
