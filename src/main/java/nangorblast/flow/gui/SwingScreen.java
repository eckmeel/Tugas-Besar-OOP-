package nangorblast.flow.gui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.logging.Logger;
import java.util.stream.IntStream;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;

import nangorblast.core.GameManager;
import nangorblast.core.GameState;
import nangorblast.core.GameWorld;
import nangorblast.core.SoundCue;
import nangorblast.flow.GameScreen;
import nangorblast.flow.Key;
import nangorblast.flow.MapMakerView;
import nangorblast.flow.menu.Menu;

/**
 * Tampilan GUI (bonus B01) memakai Java Swing, sebagai implementasi lain dari
 * {@link GameScreen}. Alur permainan (GameApp, InputHandler, GameManager)
 * tidak diubah sama sekali; ini bagian View dalam pola MVC.
 *
 * Concurrency:
 * - Method draw dipanggil dari thread game-loop/input/main. Method tersebut
 *   hanya membuat {@link Scene} (snapshot immutable) lalu meminta repaint.
 * - Menggambar dilakukan Swing di thread EDT dengan membaca Scene terakhir.
 * - Tombol keyboard dan klik mouse dari EDT dimasukkan ke BlockingQueue,
 *   lalu dibaca thread input lewat {@link #readKey()} / {@link #pollKey()}.
 */
public class SwingScreen implements GameScreen {

    private static final Logger LOG = Logger.getLogger(SwingScreen.class.getName());
    /** Repaint berkala untuk animasi kecil (air, bomb, warning). */
    private static final int ANIMATION_MILLIS = 50;

    private final BlockingQueue<Key> keys = new LinkedBlockingQueue<>();
    private final Canvas canvas = new Canvas();
    private final GameMusic music = new GameMusic();
    private final SoundEffects sfx = new SoundEffects();
    private volatile GameWorld soundWorld;
    private volatile Scene scene = new Scene.TextScene("NANGOR BLAST", List.of("Memuat..."));
    private JFrame frame;
    private Timer animation;

    @Override
    public void open() {
        runOnEdt(() -> {
            frame = new JFrame("Nangor Blast");
            frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    keys.offer(Key.special(Key.Kind.CLOSED));
                }
            });
            frame.setContentPane(canvas);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            canvas.requestFocusInWindow();
            animation = new Timer(ANIMATION_MILLIS, e -> {
                canvas.repeatHeldKeys();
                canvas.repaint();
            });
            animation.start();
        });
        LOG.info("Jendela GUI dibuka");
    }

    @Override
    public void close() {
        music.close();
        sfx.close();
        runOnEdt(() -> {
            if (animation != null) {
                animation.stop();
            }
            if (frame != null) {
                frame.dispose();
                frame = null;
            }
        });
    }

    // ------------------------------------------------------------------
    // Input
    // ------------------------------------------------------------------

    @Override
    public Key readKey() {
        try {
            return keys.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Key.special(Key.Kind.CLOSED);
        }
    }

    @Override
    public Optional<Key> pollKey() {
        return Optional.ofNullable(keys.poll());
    }

    /** Tombol gerak (WASD, panah, dan IJKL Player 2) yang boleh diulang saat ditahan. */
    static boolean isMovement(int keyCode) {
        return switch (keyCode) {
            case KeyEvent.VK_W, KeyEvent.VK_A, KeyEvent.VK_S, KeyEvent.VK_D,
                 KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT,
                 KeyEvent.VK_I, KeyEvent.VK_J, KeyEvent.VK_K, KeyEvent.VK_L -> true;
            default -> false;
        };
    }

    /** Ubah KeyEvent Swing menjadi {@link Key} milik alur permainan. */
    static Optional<Key> toKey(KeyEvent e) {
        return switch (e.getKeyCode()) {
            case KeyEvent.VK_UP -> Optional.of(Key.special(Key.Kind.ARROW_UP));
            case KeyEvent.VK_DOWN -> Optional.of(Key.special(Key.Kind.ARROW_DOWN));
            case KeyEvent.VK_LEFT -> Optional.of(Key.special(Key.Kind.ARROW_LEFT));
            case KeyEvent.VK_RIGHT -> Optional.of(Key.special(Key.Kind.ARROW_RIGHT));
            case KeyEvent.VK_ENTER -> Optional.of(Key.special(Key.Kind.ENTER));
            case KeyEvent.VK_ESCAPE -> Optional.of(Key.special(Key.Kind.ESCAPE));
            default -> {
                char c = e.getKeyChar();
                yield c != KeyEvent.CHAR_UNDEFINED && !Character.isISOControl(c)
                        ? Optional.of(Key.of(c)) : Optional.empty();
            }
        };
    }

    // ------------------------------------------------------------------
    // Gambar (dipanggil dari thread mana saja)
    // ------------------------------------------------------------------

    @Override
    public void drawMenu(Menu<?> menu, String message) {
        music.play(GameMusic.Tune.LOBBY);
        show(new Scene.MenuScene(menu.getTitle(), options(menu), message));
    }

    @Override
    public void drawText(String title, List<String> lines) {
        music.play(GameMusic.Tune.LOBBY);
        show(new Scene.TextScene(title, List.copyOf(lines)));
    }

    @Override
    public void drawGame(GameManager game) {
        GameWorld world = game.getWorld();
        if (world != soundWorld) {
            soundWorld = world;
            world.addSoundListener(sfx::play);
        }
        music.play(GameMusic.Tune.THEME);
        show(playScene(game));
    }

    @Override
    public void drawPause(GameManager game, Menu<?> pauseMenu, String message) {
        music.pause();
        show(new Scene.PauseScene(playScene(game), pauseMenu.getTitle(), options(pauseMenu), message));
    }

    @Override
    public void drawGameOver(GameManager game) {
        boolean win = game.getState() == GameState.WIN;
        music.play(win ? GameMusic.Tune.WIN : GameMusic.Tune.LOSE);
        String reason = game.getWorld().playerLives() <= 0 ? "Nyawa habis." : "Waktu habis.";
        show(new Scene.GameOverScene(win, game.getScore(), game.getWinBonus(), reason,
                game.getBestScore(), game.isNewRecord()));
    }

    @Override
    public void drawMapMaker(MapMakerView view) {
        show(new Scene.EditorScene(view));
    }

    static Scene.PlayScene playScene(GameManager game) {
        GameWorld world = game.getWorld();
        int players = world.playerCount();
        Scene.Hud hud = new Scene.Hud(
                IntStream.range(0, players).mapToObj(world::playerLives).toList(),
                game.getScore(), game.getSecondsLeft(),
                IntStream.range(0, players).mapToObj(world::selectedBombLabel).toList(),
                world.bossHealth(), world.bossMaxHealth(), world.bossVulnerable());
        return new Scene.PlayScene(hud, List.copyOf(world.mapLines()));
    }

    /** Ubah baris menu "1. Start Game" menjadi pilihan (tombol, teks). */
    static List<Scene.Option> options(Menu<?> menu) {
        List<Scene.Option> out = new ArrayList<>();
        for (String line : menu.lines()) {
            String label = line.length() > 3 ? line.substring(3) : line;
            out.add(new Scene.Option(line.charAt(0), label));
        }
        return out;
    }

    private void show(Scene next) {
        scene = next;
        canvas.repaint();
    }

    private static void runOnEdt(Runnable r) {
        if (SwingUtilities.isEventDispatchThread()) {
            r.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(r);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Gagal menjalankan GUI", e.getCause());
        }
    }

    // ------------------------------------------------------------------
    // Panel gambar
    // ------------------------------------------------------------------

    /** Panel yang menggambar Scene terakhir dan meneruskan input ke antrean. */
    private final class Canvas extends JPanel {

        private static final long serialVersionUID = 1L;
        /** Area klik dari gambar terakhir; hanya diakses di EDT. */
        private transient List<SceneRenderer.Hit> hits = List.of();
        /**
         * Tombol gerak yang sedang ditahan; hanya diakses di EDT. Diulang
         * sendiri tiap {@link #ANIMATION_MILLIS} ms supaya tidak ada jeda
         * auto-repeat keyboard (sekitar 0,5 detik) saat tombol ditahan.
         * Kecepatan jalan tetap dibatasi oleh speed Player.
         */
        private final transient Map<Integer, Key> held = new LinkedHashMap<>();

        Canvas() {
            setPreferredSize(new Dimension(SceneRenderer.BASE_W, SceneRenderer.BASE_H));
            setFocusable(true);
            setFocusTraversalKeysEnabled(false);
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_M) {
                        music.toggleMute();
                        sfx.setMuted(music.isMuted());
                        return;
                    }
                    Optional<Key> key = toKey(e);
                    if (key.isEmpty()) {
                        return;
                    }
                    // Di luar permainan (menu, Map Maker) auto-repeat OS dipakai apa adanya.
                    if (isMovement(e.getKeyCode()) && scene instanceof Scene.PlayScene) {
                        // Auto-repeat dari OS diabaikan; pengulangan diatur timer.
                        if (held.putIfAbsent(e.getKeyCode(), key.get()) == null) {
                            keys.offer(key.get());
                        }
                        return;
                    }
                    if (isMenuKey(e.getKeyCode())) {
                        sfx.play(SoundCue.MENU_CLICK);
                    }
                    keys.offer(key.get());
                }

                @Override
                public void keyReleased(KeyEvent e) {
                    held.remove(e.getKeyCode());
                }
            });
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    held.clear(); // tombol yang dilepas di jendela lain tidak terdeteksi
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    requestFocusInWindow();
                    SceneRenderer.Fit fit = SceneRenderer.Fit.of(getWidth(), getHeight());
                    int bx = (int) ((e.getX() - fit.offsetX()) / fit.scale());
                    int by = (int) ((e.getY() - fit.offsetY()) / fit.scale());
                    for (SceneRenderer.Hit hit : hits) {
                        if (hit.area().contains(bx, by)) {
                            sfx.play(SoundCue.MENU_CLICK);
                            keys.offer(hit.key());
                            return;
                        }
                    }
                }
            });
        }

        private boolean isMenuKey(int code) {
            Scene current = scene;
            if (current instanceof Scene.EditorScene) {
                return false;
            }
            if (current instanceof Scene.PlayScene) {
                return code == KeyEvent.VK_P || code == KeyEvent.VK_ESCAPE;
            }
            return true;
        }

        /** Kirim ulang tombol gerak yang ditahan, hanya saat layar permainan aktif. */
        void repeatHeldKeys() {
            if (!(scene instanceof Scene.PlayScene)) {
                return;
            }
            for (Key k : held.values()) {
                if (keys.size() < 8) {
                    keys.offer(k);
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                double pulse = (Math.sin(System.currentTimeMillis() / 180.0) + 1) / 2;
                List<SceneRenderer.Hit> newHits = new ArrayList<>();
                SceneRenderer.paint(g2, scene, getWidth(), getHeight(), pulse, newHits);
                hits = newHits;
            } finally {
                g2.dispose();
            }
        }
    }
}
