package nangorblast;

import java.util.Arrays;
import java.util.List;

import nangorblast.core.GameLog;
import nangorblast.core.GameManager;
import nangorblast.core.GameWorld;
import nangorblast.flow.GameApp;
import nangorblast.flow.LanternaScreen;
import nangorblast.flow.LanternaScreen.DisplayMode;
import nangorblast.map.MapTheme;
import nangorblast.world.NangorWorld;

/**
 * Entry point Nangor Blast.
 *
 * Argumen opsional:
 *   --window   selalu buka jendela terminal Lanterna
 *   --terminal selalu pakai terminal tempat program dijalankan
 */
public final class Main {

    private Main() { }

    public static void main(String[] args) {
        GameLog.init();
        List<String> flags = Arrays.asList(args);
        DisplayMode mode = flags.contains("--window") ? DisplayMode.WINDOW
                : flags.contains("--terminal") ? DisplayMode.TERMINAL
                : DisplayMode.AUTO;

        GameWorld world = new NangorWorld(MapTheme.BLUE_RESORT);
        GameManager game = new GameManager(world);
        new GameApp(game, new LanternaScreen(mode)).run();
        System.exit(0);
    }
}
