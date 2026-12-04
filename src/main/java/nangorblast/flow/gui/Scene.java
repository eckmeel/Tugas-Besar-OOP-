package nangorblast.flow.gui;

import java.util.List;

import nangorblast.flow.MapMakerView;

sealed interface Scene {
    record Option(char key, String label) { }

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

    record MenuScene(String title, List<Option> options, String message) implements Scene { }

    record TextScene(String title, List<String> lines) implements Scene { }

    record PlayScene(Hud hud, List<String> map) implements Scene { }

    record PauseScene(PlayScene play, String title, List<Option> options, String message) implements Scene { }

    record EditorScene(MapMakerView view) implements Scene { }

    record GameOverScene(boolean win, int finalScore, int winBonus, String reason, int best, boolean newRecord)
            implements Scene { }
}
