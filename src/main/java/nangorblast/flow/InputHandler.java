package nangorblast.flow;

import java.util.Optional;
import java.util.logging.Logger;

import nangorblast.core.GameManager;
import nangorblast.core.GameState;
import nangorblast.core.exception.InvalidInputException;
import nangorblast.flow.menu.Menu;
import nangorblast.flow.menu.PauseChoice;

/**
 * Membaca keyboard selama satu sesi permainan di thread "input" (F09.3 User Input).
 *
 * Arti tombol bergantung pada state:
 * - PLAYING: tombol gerak/bomb diteruskan ke GameManager, P/Esc menjeda.
 * - PAUSED : memilih menu pause (lanjut, restart, menu utama).
 * - WIN/LOSE: Enter kembali ke menu utama.
 */
public class InputHandler implements Runnable {

    private static final Logger LOG = Logger.getLogger(InputHandler.class.getName());
    private static final long POLL_MILLIS = 10;

    private final GameManager game;
    private final GameScreen screen;
    private final KeyBindings bindings;
    private final Menu<PauseChoice> pauseMenu;

    private volatile boolean sessionOver;
    private volatile boolean windowClosed;
    private volatile boolean retryRequested;

    public InputHandler(GameManager game, GameScreen screen, KeyBindings bindings, Menu<PauseChoice> pauseMenu) {
        this.game = game;
        this.screen = screen;
        this.bindings = bindings;
        this.pauseMenu = pauseMenu;
    }

    @Override
    public void run() {
        while (!sessionOver) {
            Optional<Key> polled = screen.pollKey();
            if (polled.isEmpty()) {
                sleep();
                continue;
            }
            Key key = polled.get();
            if (key.isClosed()) {
                windowClosed = true;
                finish();
                break;
            }
            switch (game.getState()) {
                case PLAYING -> onPlaying(key);
                case PAUSED -> onPaused(key);
                case WIN, LOSE -> onGameOver(key);
                case MENU -> sessionOver = true;
            }
        }
    }

    private void onPlaying(Key key) {
        if (bindings.isPause(key)) {
            if (game.pauseGame()) {
                screen.drawPause(game, pauseMenu, null);
            }
            return;
        }
        bindings.actionFor(key).ifPresent(game::submit);
    }

    private void onPaused(Key key) {
        if (bindings.isPause(key)) {
            game.resumeGame();
            return;
        }
        try {
            switch (pauseMenu.choose(key)) {
                case RESUME -> game.resumeGame();
                case RESTART -> game.restartGame();
                case MAIN_MENU -> finish();
            }
        } catch (InvalidInputException e) {
            LOG.fine(e.getMessage());
            screen.drawPause(game, pauseMenu, e.getMessage());
        }
    }

    private void onGameOver(Key key) {
        if (key.is('r')) {
            retryRequested = true;
            finish();
        } else if (key.kind() == Key.Kind.ENTER) {
            finish();
        }
    }

    private void finish() {
        game.backToMenu();
        sessionOver = true;
    }

    private void sleep() {
        try {
            Thread.sleep(POLL_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            finish();
        }
    }

    /** True jika sesi berakhir karena jendela/terminal ditutup. */
    public boolean isWindowClosed() {
        return windowClosed;
    }

    public boolean isRetryRequested() {
        return retryRequested && !windowClosed;
    }

    /** Dipakai jika state berubah ke MENU dari luar thread input. */
    public boolean isSessionOver() {
        return sessionOver || game.getState() == GameState.MENU;
    }
}
