package nangorblast.flow;

import nangorblast.core.GameConfig;
import nangorblast.core.GameManager;
import nangorblast.core.GameState;
import nangorblast.core.TickLoop;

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
        if (game.getState() == GameState.PLAYING) {
            screen.drawGame(game);
        }
    }
}
