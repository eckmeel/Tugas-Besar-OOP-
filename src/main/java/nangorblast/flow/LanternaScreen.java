package nangorblast.flow;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFrame;

import nangorblast.core.GameManager;
import nangorblast.core.GameState;
import nangorblast.core.GameWorld;
import nangorblast.flow.menu.Menu;

/**
 * Implementasi {@link GameScreen} memakai library Lanterna, supaya input
 * keyboard bisa dibaca secara real-time tanpa menekan Enter.
 *
 * Di Linux/macOS game berjalan langsung di terminal. Di Windows, Lanterna
 * membuka jendela terminal sendiri karena console Windows tidak bisa
 * membaca tombol secara real-time tanpa library native.
 *
 * Method draw di-synchronized karena dipanggil dari thread game-loop dan
 * thread input.
 */
public class LanternaScreen implements GameScreen {

    /** Cara menampilkan game. */
    public enum DisplayMode {
        /** Terminal biasa di Linux/macOS, jendela terminal di Windows. */
        AUTO,
        /** Selalu buka jendela terminal Lanterna. */
        WINDOW,
        /** Selalu pakai terminal tempat program dijalankan. */
        TERMINAL
    }

    private static final int COLS = 74;
    private static final int ROWS = 26;
    private static final String CONTROLS_1 = "WASD/panah: gerak   B/spasi: pasang bomb   Q: detonate";
    private static final String CONTROLS_2 = "N/E/R: pilih Normal/Pumped/Remote bomb   P/Esc: pause";

    private final DisplayMode mode;
    private Screen screen;

    public LanternaScreen(DisplayMode mode) {
        this.mode = mode;
    }

    @Override
    public void open() {
        DefaultTerminalFactory factory = new DefaultTerminalFactory()
                .setInitialTerminalSize(new TerminalSize(COLS, ROWS))
                .setTerminalEmulatorTitle("Nangor Blast");
        boolean windows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
        switch (mode) {
            case WINDOW -> factory.setPreferTerminalEmulator(true);
            case TERMINAL -> factory.setForceTextTerminal(true);
            case AUTO -> factory.setPreferTerminalEmulator(windows);
        }
        try {
            screen = factory.createScreen();
            screen.startScreen();
            screen.setCursorPosition(null);
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal membuka layar permainan", e);
        }
        Terminal terminal = ((com.googlecode.lanterna.screen.TerminalScreen) screen).getTerminal();
        if (terminal instanceof SwingTerminalFrame frame) {
            // Menutup jendela = keluar dari permainan.
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    System.exit(0);
                }
            });
        }
    }

    @Override
    public synchronized void close() {
        if (screen == null) {
            return;
        }
        try {
            screen.stopScreen();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } finally {
            screen = null;
        }
    }

    // ------------------------------------------------------------------
    // Input
    // ------------------------------------------------------------------

    @Override
    public Key readKey() {
        try {
            return toKey(screen.readInput());
        } catch (IOException e) {
            return Key.special(Key.Kind.CLOSED);
        }
    }

    @Override
    public Optional<Key> pollKey() {
        try {
            KeyStroke stroke = screen.pollInput();
            return stroke == null ? Optional.empty() : Optional.of(toKey(stroke));
        } catch (IOException e) {
            return Optional.of(Key.special(Key.Kind.CLOSED));
        }
    }

    private static Key toKey(KeyStroke stroke) {
        if (stroke == null) {
            return Key.special(Key.Kind.CLOSED);
        }
        return switch (stroke.getKeyType()) {
            case Character -> Key.of(stroke.getCharacter());
            case ArrowUp -> Key.special(Key.Kind.ARROW_UP);
            case ArrowDown -> Key.special(Key.Kind.ARROW_DOWN);
            case ArrowLeft -> Key.special(Key.Kind.ARROW_LEFT);
            case ArrowRight -> Key.special(Key.Kind.ARROW_RIGHT);
            case Enter -> Key.special(Key.Kind.ENTER);
            case Escape -> Key.special(Key.Kind.ESCAPE);
            case EOF -> Key.special(Key.Kind.CLOSED);
            default -> Key.special(Key.Kind.OTHER);
        };
    }

    // ------------------------------------------------------------------
    // Gambar
    // ------------------------------------------------------------------

    @Override
    public synchronized void drawMenu(Menu<?> menu, String message) {
        TextGraphics g = begin();
        drawLogo(g, 1);
        int row = 9;
        bold(g, TextColor.ANSI.YELLOW_BRIGHT);
        g.putString(4, row, menu.getTitle());
        plain(g, TextColor.ANSI.WHITE);
        row += 2;
        for (String line : menu.lines()) {
            g.putString(6, row++, line);
        }
        row++;
        if (message != null) {
            plain(g, TextColor.ANSI.RED_BRIGHT);
            g.putString(4, row, message);
        }
        plain(g, TextColor.ANSI.WHITE);
        g.putString(4, ROWS - 2, "Tekan angka pilihan.");
        end();
    }

    @Override
    public synchronized void drawText(String title, List<String> lines) {
        TextGraphics g = begin();
        bold(g, TextColor.ANSI.YELLOW_BRIGHT);
        g.putString(2, 1, title);
        plain(g, TextColor.ANSI.WHITE);
        int row = 3;
        for (String line : lines) {
            g.putString(2, row++, line);
        }
        end();
    }

    @Override
    public synchronized void drawGame(GameManager game) {
        TextGraphics g = begin();
        drawPlayfield(g, game);
        end();
    }

    @Override
    public synchronized void drawPause(GameManager game, Menu<?> pauseMenu, String message) {
        TextGraphics g = begin();
        drawPlayfield(g, game);
        int top = 6;
        int left = 10;
        int width = 44;
        int height = pauseMenu.lines().size() + (message == null ? 5 : 7);
        plain(g, TextColor.ANSI.WHITE);
        g.setBackgroundColor(TextColor.ANSI.BLUE);
        g.fillRectangle(new com.googlecode.lanterna.TerminalPosition(left, top),
                new TerminalSize(width, height), ' ');
        bold(g, TextColor.ANSI.YELLOW_BRIGHT);
        g.putString(left + 2, top + 1, pauseMenu.getTitle());
        plain(g, TextColor.ANSI.WHITE);
        int row = top + 3;
        for (String line : pauseMenu.lines()) {
            g.putString(left + 2, row++, line);
        }
        if (message != null) {
            plain(g, TextColor.ANSI.RED_BRIGHT);
            g.putString(left + 2, row + 1, fit(message, width - 4));
        }
        g.setBackgroundColor(TextColor.ANSI.DEFAULT);
        end();
    }

    @Override
    public synchronized void drawGameOver(GameManager game) {
        TextGraphics g = begin();
        boolean win = game.getState() == GameState.WIN;
        drawLogo(g, 1);
        bold(g, win ? TextColor.ANSI.GREEN_BRIGHT : TextColor.ANSI.RED_BRIGHT);
        g.putString(4, 9, win ? "MISI BERHASIL! Deeper keluar dengan selamat." : "MISI GAGAL...");
        plain(g, TextColor.ANSI.WHITE);
        int row = 11;
        if (win) {
            g.putString(4, row++, "Skor permainan : " + (game.getScore() - game.getWinBonus()));
            g.putString(4, row++, "Bonus akhir    : " + game.getWinBonus() + " (nyawa x100 + detik x10)");
        } else {
            String reason = game.getWorld().playerLives() <= 0 ? "Nyawa habis." : "Waktu habis.";
            g.putString(4, row++, reason);
        }
        bold(g, TextColor.ANSI.YELLOW_BRIGHT);
        g.putString(4, row + 1, "SKOR AKHIR     : " + game.getScore());
        plain(g, TextColor.ANSI.WHITE);
        if (game.isNewRecord()) {
            bold(g, TextColor.ANSI.YELLOW_BRIGHT);
            g.putString(4, row + 2, "REKOR BARU!");
            plain(g, TextColor.ANSI.WHITE);
        } else {
            g.putString(4, row + 2, "Rekor level    : " + game.getBestScore());
        }
        g.putString(4, ROWS - 2, "Tekan R untuk coba lagi, Enter untuk kembali ke menu utama.");
        end();
    }

    private void drawPlayfield(TextGraphics g, GameManager game) {
        GameWorld world = game.getWorld();
        bold(g, TextColor.ANSI.CYAN_BRIGHT);
        g.putString(2, 0, "NANGOR BLAST");
        plain(g, TextColor.ANSI.WHITE);
        boolean coop = world.playerCount() > 1;
        if (coop) {
            // B04: status tiap pemain di baris 1, skor dan waktu bersama di baris 2.
            String players = String.format("P1 Nyawa: %d Bomb: %s   |   P2 Nyawa: %d Bomb: %s",
                    world.playerLives(0), world.selectedBombLabel(0), world.playerLives(1), world.selectedBombLabel(1));
            g.putString(2, 1, fit(players, COLS - 4));
            g.putString(2, 2, fit(String.format("Skor: %d   Waktu: %d", game.getScore(), game.getSecondsLeft()), COLS - 4));
        } else {
            String hud = String.format("Nyawa: %d   Skor: %d   Waktu: %d   Bomb: %s",
                    world.playerLives(), game.getScore(), game.getSecondsLeft(), world.selectedBombLabel());
            g.putString(2, 1, fit(hud, COLS - 4));
        }

        int row = 3;
        for (String line : world.mapLines()) {
            int col = 4;
            for (char c : line.toCharArray()) {
                g.setForegroundColor(colorOf(c));
                g.setCharacter(col, row, c);
                col += 2;
            }
            row++;
        }
        plain(g, TextColor.ANSI.WHITE);
        if (coop) {
            g.putString(2, row + 1, fit(KeyBindings.COOP_HELP.get(0), COLS - 4));
            g.putString(2, row + 2, fit(KeyBindings.COOP_HELP.get(1), COLS - 4));
            g.putString(2, row + 3, "P/Esc: pause");
        } else {
            g.putString(2, row + 1, CONTROLS_1);
            g.putString(2, row + 2, CONTROLS_2);
        }
        bossLine(g, world, row + 5);
    }

    private void bossLine(TextGraphics g, GameWorld world, int row) {
        int max = world.bossMaxHealth();
        if (max <= 0) {
            return;
        }
        int hp = Math.max(0, world.bossHealth());
        String bar = "#".repeat(hp) + "-".repeat(Math.max(0, max - hp));
        String status = hp == 0 ? "boss sudah kalah!"
                : world.bossVulnerable() ? "LEMAH! Serang sekarang!" : "kebal, tunggu Tail Splash/Tsunami selesai";
        if (world.bossVulnerable()) {
            bold(g, TextColor.ANSI.YELLOW_BRIGHT);
        }
        g.putString(2, row, fit("Leviathan [" + bar + "] " + hp + "/" + max + "  " + status, COLS - 4));
        plain(g, TextColor.ANSI.WHITE);
    }

    /** Map Maker (B03): grid berwarna dengan kursor, isi terpilih, dan pesan. */
    @Override
    public synchronized void drawMapMaker(MapMakerView view) {
        TextGraphics g = begin();
        bold(g, TextColor.ANSI.YELLOW_BRIGHT);
        g.putString(2, 0, "MAP MAKER");
        plain(g, TextColor.ANSI.WHITE);
        int top = 2;
        for (int y = 0; y < view.rows().size(); y++) {
            String line = view.rows().get(y);
            for (int x = 0; x < line.length(); x++) {
                int col = 4 + x * 3;
                boolean here = x == view.cursorX() && y == view.cursorY();
                if (here) {
                    bold(g, TextColor.ANSI.YELLOW_BRIGHT);
                    g.setCharacter(col - 1, top + y, '[');
                    g.setCharacter(col + 1, top + y, ']');
                }
                g.setForegroundColor(colorOf(line.charAt(x)));
                g.setCharacter(col, top + y, line.charAt(x));
                plain(g, TextColor.ANSI.WHITE);
            }
        }
        // Palet di kanan grid.
        int px = 47;
        bold(g, TextColor.ANSI.CYAN_BRIGHT);
        g.putString(px, top, "ISI (Q/E)");
        for (int i = 0; i < view.palette().size(); i++) {
            boolean selected = i == view.brushIndex();
            char c = view.palette().get(i);
            if (selected) {
                bold(g, TextColor.ANSI.YELLOW_BRIGHT);
            } else {
                plain(g, TextColor.ANSI.WHITE);
            }
            g.putString(px, top + 1 + i, selected ? ">" : " ");
            g.setForegroundColor(colorOf(c));
            g.setCharacter(px + 2, top + 1 + i, c);
            g.setForegroundColor(selected ? TextColor.ANSI.YELLOW_BRIGHT : TextColor.ANSI.WHITE);
            String label = view.labels().get(i).replace("Power-Up ", "");
            g.putString(px + 4, top + 1 + i, fit(label, COLS - px - 5));
        }
        int row = top + view.rows().size() + 1;
        plain(g, TextColor.ANSI.WHITE);
        g.putString(2, row++, fit("Kursor: kolom " + (view.cursorX() + 1) + " baris " + (view.cursorY() + 1)
                + "   Isi: " + view.brush() + " " + view.brushLabel(), 46));
        // Pesan di bawah palet supaya bisa memakai lebar penuh.
        row = Math.max(row, top + view.palette().size() + 2);
        if (!view.status().isEmpty()) {
            plain(g, view.error() ? TextColor.ANSI.RED_BRIGHT : TextColor.ANSI.GREEN_BRIGHT);
            g.putString(2, row++, fit(view.status(), COLS - 4));
        }
        plain(g, view.error() ? TextColor.ANSI.RED : TextColor.ANSI.WHITE);
        int room = ROWS - MapMakerView.CONTROLS.size() - row;
        for (String d : view.details().stream().limit(Math.max(0, room)).toList()) {
            g.putString(4, row++, fit("- " + d, COLS - 6));
        }
        plain(g, TextColor.ANSI.WHITE);
        row = ROWS - MapMakerView.CONTROLS.size();
        for (String c : MapMakerView.CONTROLS) {
            g.putString(2, row++, c);
        }
        end();
    }

    private void drawLogo(TextGraphics g, int top) {
        String[] logo = {
            " _  _   _   _  _  ___  ___  ___   ___ _      _   ___ _____ ",
            "| \\| | /_\\ | \\| |/ __|/ _ \\| _ \\ | _ ) |    /_\\ / __|_   _|",
            "| .` |/ _ \\| .` | (_ | (_) |   / | _ \\ |__ / _ \\\\__ \\ | |  ",
            "|_|\\_/_/ \\_\\_|\\_|\\___|\\___/|_|_\\ |___/____/_/ \\_\\___/ |_|  ",
        };
        bold(g, TextColor.ANSI.CYAN_BRIGHT);
        for (int i = 0; i < logo.length; i++) {
            g.putString(2, top + i, logo[i]);
        }
        plain(g, TextColor.ANSI.WHITE);
        g.putString(2, top + logo.length + 1, "Bantu Deeper menetralkan makhluk anomali di Nangor Falls!");
    }

    /** Warna setiap simbol legenda F07.2. */
    private static TextColor colorOf(char c) {
        return switch (c) {
            case '#' -> TextColor.ANSI.WHITE;
            case 'D', 'R' -> TextColor.ANSI.YELLOW;
            case 'P' -> TextColor.ANSI.GREEN_BRIGHT;
            case '2' -> TextColor.ANSI.YELLOW_BRIGHT;
            case 'E' -> TextColor.ANSI.RED_BRIGHT;
            case 'B' -> TextColor.ANSI.MAGENTA_BRIGHT;
            case 'b' -> TextColor.ANSI.YELLOW_BRIGHT;
            case 'X' -> TextColor.ANSI.CYAN_BRIGHT;
            case 'W', 'I' -> TextColor.ANSI.BLUE_BRIGHT;
            case 'S', 'G', 'g' -> TextColor.ANSI.CYAN;
            case 'H', 'L', '*' -> TextColor.ANSI.RED;
            case '!' -> TextColor.ANSI.YELLOW_BRIGHT;
            case '+', 'f', 's', 'r', 'h' -> TextColor.ANSI.GREEN;
            case 'o', 'O', '@' -> TextColor.ANSI.MAGENTA;
            default -> TextColor.ANSI.WHITE;
        };
    }

    private TextGraphics begin() {
        screen.doResizeIfNecessary();
        screen.clear();
        TextGraphics g = screen.newTextGraphics();
        plain(g, TextColor.ANSI.WHITE);
        return g;
    }

    private void end() {
        try {
            screen.refresh();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void bold(TextGraphics g, TextColor color) {
        g.setForegroundColor(color);
        g.enableModifiers(SGR.BOLD);
    }

    private static void plain(TextGraphics g, TextColor color) {
        g.setForegroundColor(color);
        g.disableModifiers(SGR.BOLD);
    }

    private static String fit(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }
}
