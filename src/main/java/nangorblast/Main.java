package nangorblast;

import java.util.Arrays;
import java.util.List;

import nangorblast.core.GameLog;
import nangorblast.flow.GameApp;
import nangorblast.flow.GameScreen;
import nangorblast.flow.LanternaScreen;
import nangorblast.flow.LanternaScreen.DisplayMode;
import nangorblast.flow.gui.SwingScreen;
import nangorblast.map.MapTheme;
import nangorblast.map.editor.MapEditor;
import nangorblast.map.exception.MapLoadException;
import nangorblast.world.NangorWorld;

/**
 * Entry point Nangor Blast.
 *
 * Argumen opsional:
 *   --gui      tampilan GUI Java Swing (bonus B01)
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

        MapTheme theme = MapTheme.BLUE_RESORT;
        GameScreen screen = flags.contains("--gui") ? new SwingScreen() : new LanternaScreen(mode);
        MapEditor editor = new MapEditor(theme);
        try {
            editor.loadDefault();
        } catch (MapLoadException e) {
            // Editor tetap bisa dipakai dari map kosong.
            System.err.println(e.getMessage());
        }
        new GameApp(setup -> new NangorWorld(theme, setup), theme.layoutPath(), editor, screen).run();
        System.exit(0);
    }
}
