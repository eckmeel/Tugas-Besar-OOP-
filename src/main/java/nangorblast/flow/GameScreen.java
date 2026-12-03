package nangorblast.flow;

import java.util.List;
import java.util.Optional;

import nangorblast.core.GameManager;
import nangorblast.flow.menu.Menu;

public interface GameScreen {

    void open();

    void close();

    Key readKey();

    Optional<Key> pollKey();

    void drawMenu(Menu<?> menu, String message);

    void drawText(String title, List<String> lines);

    void drawGame(GameManager game);

    void drawPause(GameManager game, Menu<?> pauseMenu, String message);

    void drawGameOver(GameManager game);
    default void drawMapMaker(MapMakerView view) {
        drawText("MAP MAKER", view.asText());
    }
}
