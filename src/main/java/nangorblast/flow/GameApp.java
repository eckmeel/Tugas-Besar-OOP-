package nangorblast.flow;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.logging.Logger;

import nangorblast.core.Difficulty;
import nangorblast.core.GameManager;
import nangorblast.core.GameSetup;
import nangorblast.core.GameState;
import nangorblast.core.GameWorld;
import nangorblast.core.exception.GameInitException;
import nangorblast.core.exception.InvalidInputException;
import nangorblast.flow.menu.DifficultyChoice;
import nangorblast.flow.menu.MainMenuChoice;
import nangorblast.flow.menu.Menu;
import nangorblast.flow.menu.PauseChoice;
import nangorblast.map.editor.MapEditor;

/**
 * Alur besar program (F09.1): menu utama, How to Play, sesi permainan, Exit,
 * ditambah Local Multiplayer (B04) dan Map Maker (B03).
 *
 * Setiap sesi permainan membuat {@link GameWorld} dan {@link GameManager}
 * baru dari {@link GameSetup} yang dipilih (jumlah pemain dan file map),
 * sehingga map buatan Map Maker langsung terbaca dan divalidasi ulang.
 *
 * Thread yang terlibat:
 * - main      : menu utama, Map Maker, menunggu sesi permainan selesai
 * - input     : membaca keyboard selama permainan
 * - game-loop : menjalankan Game Process dan menggambar map
 * - loop lain dari GameWorld, misalnya enemy-loop
 */
public class GameApp {

    private static final Logger LOG = Logger.getLogger(GameApp.class.getName());

    private final Function<GameSetup, GameWorld> worldFactory;
    private final Path defaultMap;
    private final MapEditor editor;
    private final GameScreen screen;
    private final Menu<MainMenuChoice> mainMenu = MainMenuChoice.createMenu();
    private final Menu<PauseChoice> pauseMenu = PauseChoice.createMenu();
    private final Menu<DifficultyChoice> difficultyMenu = DifficultyChoice.createMenu();

    /**
     * @param worldFactory membuat dunia permainan untuk satu sesi
     * @param defaultMap   file map bawaan
     * @param editor       model Map Maker; map buatannya disimpan di {@link MapEditor#CUSTOM_MAP}
     */
    public GameApp(Function<GameSetup, GameWorld> worldFactory, Path defaultMap, MapEditor editor,
                   GameScreen screen) {
        this.worldFactory = worldFactory;
        this.defaultMap = defaultMap;
        this.editor = editor;
        this.screen = screen;
    }

    public void run() {
        screen.open();
        try {
            mainMenuLoop();
        } finally {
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
<<<<<<< HEAD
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
=======
                boolean keepRunning = switch (mainMenu.choose(key)) {
                    case START_GAME -> startSession(1);
                    case MULTIPLAYER -> startSession(2);
                    case MAP_MAKER -> new MapMakerSession(screen, editor, MapEditor.CUSTOM_MAP).run();
                    case HOW_TO_PLAY -> showText(HowToPlay.TITLE, HowToPlay.LINES);
                    case EXIT -> false;
                };
                if (!keepRunning) {
                    return;
>>>>>>> origin/feat/B01-gui
                }
            } catch (InvalidInputException e) {
                message = e.getMessage();
            }
        }
    }

    /** @return false jika jendela ditutup */
    private boolean showText(String title, List<String> lines) {
        screen.drawText(title, lines);
        return !screen.readKey().isClosed();
    }

    /**
     * Pilih map lalu mainkan satu sesi.
     *
     * @return false jika jendela ditutup sehingga program harus berhenti
     */
    private boolean startSession(int players) {
        Optional<Path> map;
        try {
            map = chooseMap();
        } catch (WindowClosedException e) {
            return false;
        }
        if (map.isEmpty()) {
            return true; // kembali ke menu utama
        }
        if (players > 1) {
            List<String> lines = new ArrayList<>(List.of(
                    "Dua pemain bekerja sama di map yang sama. Skor dan waktu dipakai bersama.",
                    "Power-Up hanya untuk pemain yang mengambilnya.",
                    "Ledakan melukai kedua pemain, termasuk pemilik bomb.",
                    "",
                    "MENANG: seluruh Boss kalah dan minimal satu pemain sampai di pintu keluar.",
                    "KALAH : waktu habis atau nyawa kedua pemain habis.",
                    "",
                    "Kontrol:"));
            KeyBindings.COOP_HELP.forEach(l -> lines.add("  " + l));
            lines.add("  P/Esc pause");
            lines.add("");
            lines.add("Player 1 = P, Player 2 = 2. Tekan tombol apa saja untuk mulai.");
            if (!showText("LOCAL MULTIPLAYER", lines)) {
                return false;
            }
        }
        return playSession(new GameSetup(players, map.get()));
    }

    /**
     * Jika ada map buatan Map Maker, tanyakan map mana yang dimainkan.
     *
     * @return kosong jika pemain membatalkan (Esc)
     */
    private Optional<Path> chooseMap() throws WindowClosedException {
        if (!Files.exists(MapEditor.CUSTOM_MAP)) {
            return Optional.of(defaultMap);
        }
        Menu<Path> menu = new Menu<Path>("PILIH MAP")
                .add('1', "Map bawaan (" + editor.getTheme().displayName() + ")", defaultMap)
                .add('2', "Map buatan (" + MapEditor.CUSTOM_MAP.getFileName() + ")", MapEditor.CUSTOM_MAP);
        String message = "Esc untuk kembali.";
        while (true) {
            screen.drawMenu(menu, message);
            Key key = screen.readKey();
            if (key.isClosed()) {
                throw new WindowClosedException();
            }
            if (key.kind() == Key.Kind.ESCAPE || key.is('p')) {
                return Optional.empty();
            }
            try {
                return Optional.of(menu.choose(key));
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
<<<<<<< HEAD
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
=======
    private boolean playSession(GameSetup setup) {
        GameManager game = new GameManager(worldFactory.apply(setup));
        game.addStateListener((previous, current) -> {
            if (current.isGameOver()) {
                screen.drawGameOver(game);
            } else if (current == GameState.PLAYING && previous == GameState.PAUSED) {
                screen.drawGame(game);
            }
        });
>>>>>>> origin/feat/B01-gui
        try {
            game.startGame(new GameLoop(game, screen), difficulty);
        } catch (GameInitException e) {
            LOG.warning("Gagal memulai permainan: " + e.getMessage());
            List<String> lines = new ArrayList<>(e.getMessage().lines().toList());
            lines.add("");
            lines.add("Perbaiki map lewat Map Maker, lalu coba lagi.");
            lines.add("Tekan tombol apa saja untuk kembali ke menu.");
            return showText("PERMAINAN TIDAK DAPAT DIMULAI", lines);
        }
        InputHandler input = new InputHandler(game, screen, new KeyBindings(setup.players()), pauseMenu);
        Thread inputThread = new Thread(input, "input");
        inputThread.start();
        try {
            inputThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            game.backToMenu();
            return false;
        } finally {
            game.backToMenu();
        }
        return !input.isWindowClosed();
    }

    /** Jendela ditutup saat menunggu pilihan. */
    private static final class WindowClosedException extends Exception {
        private static final long serialVersionUID = 1L;
    }
}
