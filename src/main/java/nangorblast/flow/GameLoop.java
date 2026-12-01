package nangorblast.flow;

import nangorblast.core.GameConfig;
import nangorblast.core.GameManager;
import nangorblast.core.GameState;
import nangorblast.core.TickLoop;

/**
 * Loop utama permainan (F09.3) yang berjalan di thread "game-loop".
 * Setiap tick: jalankan satu siklus Game Process, lalu gambar ulang map.
 */
public class GameLoop extends TickLoop {

    private final GameManager game;
    private final GameScreen screen;

    public GameLoop(GameManager game, GameScreen screen) {
        super("game-loop", GameConfig.GAME_TICK_MILLIS);
        this.game = game;
        this.screen = screen;
    }

    @Override
    protected void onTick(double dt) {
        game.tick(dt);
        // Jika tick ini mengakhiri permainan, layar akhir sudah digambar oleh listener.
        if (game.getState() == GameState.PLAYING) {
            screen.drawGame(game);
        }
    }
}
