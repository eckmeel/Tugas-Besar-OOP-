package nangorblast.flow;

import java.util.List;
import java.util.logging.Logger;

import nangorblast.core.Difficulty;
import nangorblast.core.GameManager;
import nangorblast.core.GameState;
import nangorblast.core.exception.GameInitException;
import nangorblast.core.exception.InvalidInputException;
import nangorblast.flow.menu.DifficultyChoice;
import nangorblast.flow.menu.MainMenuChoice;
import nangorblast.flow.menu.Menu;
import nangorblast.flow.menu.PauseChoice;

/**
 * Alur besar program (F09.1): menu utama, How to Play, sesi permainan, Exit.
 *
 * Thread yang terlibat:
 * - main      : menu utama, menunggu sesi permainan selesai
 * - input     : membaca keyboard selama permainan
 * - game-loop : menjalankan Game Process dan menggambar map
 * - loop lain dari GameWorld, misalnya enemy-loop
 */
public class GameApp {

    private static final Logger LOG = Logger.getLogger(GameApp.class.getName());

    private final GameManager game;
    private final GameScreen screen;
    private final KeyBindings bindings = new KeyBindings();
    private final Menu<MainMenuChoice> mainMenu = MainMenuChoice.createMenu();
    private final Menu<PauseChoice> pauseMenu = PauseChoice.createMenu();
    private final Menu<DifficultyChoice> difficultyMenu = DifficultyChoice.createMenu();

    public GameApp(GameManager game, GameScreen screen) {
        this.game = game;
        this.screen = screen;
        game.addStateListener((previous, current) -> {
            if (current.isGameOver()) {
                screen.drawGameOver(game);
            } else if (current == GameState.PLAYING && previous == GameState.PAUSED) {
                screen.drawGame(game);
            }
        });
    }

    public void run() {
        screen.open();
        try {
            mainMenuLoop();
        } finally {
            game.backToMenu();
            screen.close();
            LOG.info("Program selesai");
        }
    }

    private void mainMenuLoop() {
        String message = null;
        while (true) {
            screen.drawMenu(mainMenu, message);
            message = null;
            Key key = screen.readKey();
            if (key.isClosed()) {
                return;
            }
            try {
                switch (mainMenu.choose(key)) {
                    case START_GAME -> {
                        DifficultyChoice choice = chooseDifficulty();
                        if (choice == null) {
                            return;
                        }
                        if (choice != DifficultyChoice.BACK && !playSession(choice.difficulty().orElseThrow())) {
                            return;
                        }
                    }
                    case HOW_TO_PLAY -> {
                        screen.drawText(HowToPlay.TITLE, HowToPlay.LINES);
                        if (screen.readKey().isClosed()) {
                            return;
                        }
                    }
                    case EXIT -> {
                        return;
                    }
                }
            } catch (InvalidInputException e) {
                message = e.getMessage();
            }
        }
    }

    /**
     * Jalankan satu sesi permainan sampai pemain kembali ke menu.
     *
     * @return false jika jendela ditutup sehingga program harus berhenti
     */
    private DifficultyChoice chooseDifficulty() {
        String message = null;
        while (true) {
            screen.drawMenu(difficultyMenu, message);
            Key key = screen.readKey();
            if (key.isClosed()) {
                return null;
            }
            try {
                return difficultyMenu.choose(key);
            } catch (InvalidInputException e) {
                message = e.getMessage();
            }
        }
    }

    private boolean playSession(Difficulty difficulty) {
        try {
            game.startGame(new GameLoop(game, screen), difficulty);
        } catch (GameInitException e) {
            LOG.warning("Gagal memulai permainan: " + e.getMessage());
            screen.drawText("PERMAINAN TIDAK DAPAT DIMULAI",
                    List.of(e.getMessage(), "", "Tekan tombol apa saja untuk kembali ke menu."));
            return !screen.readKey().isClosed();
        }
        InputHandler input = new InputHandler(game, screen, bindings, pauseMenu);
        Thread inputThread = new Thread(input, "input");
        inputThread.start();
        try {
            inputThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            game.backToMenu();
            return false;
        }
        return !input.isWindowClosed();
    }
}
