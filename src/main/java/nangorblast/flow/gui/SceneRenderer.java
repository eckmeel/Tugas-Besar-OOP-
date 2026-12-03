package nangorblast.flow.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import nangorblast.flow.Key;
import nangorblast.flow.MapMakerView;

/**
 * Menggambar satu {@link Scene} ke Graphics2D.
 *
 * Semua koordinat memakai ukuran dasar {@link #BASE_W} x {@link #BASE_H},
 * lalu diskalakan supaya pas dengan ukuran jendela. Kelas ini tidak tahu
 * apa-apa soal JFrame, sehingga bisa dipakai juga untuk menggambar ke
 * BufferedImage (misalnya untuk screenshot dokumentasi buklet).
 */
final class SceneRenderer {

    static final int BASE_W = 960;
    static final int BASE_H = 560;

    static final int TILE = 44;
    static final int MAP_X = 24;
    static final int MAP_Y = 84;

    private static final Color BG = new Color(0x14171F);
    private static final Color PANEL = new Color(0x1F2430);
    private static final Color PANEL_EDGE = new Color(0x3A4254);
    private static final Color TEXT = new Color(0xE8EAF0);
    private static final Color MUTED = new Color(0x9AA3B5);
    private static final Color ACCENT = new Color(0x4FC3F7);
    private static final Color GOLD = new Color(0xFFCA28);
    private static final Color DANGER = new Color(0xFF5252);

    private static final String[][] LEGEND = {
        {"P", "Bajak laut (kamu)"}, {"E", "Perompak"}, {"B", "Leviathan (boss)"}, {"X", "Kapal (keluar)"},
        {"D", "Peti harta (hancur)"}, {"#", "Batu karang"}, {"W", "Air (lambat)"}, {"S", "Switch (tuas)"},
        {"G", "Gate kayu"}, {"o", "Bomb"}, {"!", "Serangan boss"}, {"r", "Remote Detonator"},
    };
    private static final String[][] CONTROLS = {
        {"WASD / panah", "Gerak / tendang bomb"}, {"B / Spasi", "Pasang bomb"}, {"N / E / R", "Normal/Pumped/Remote"},
        {"Q", "Ledakkan Remote"}, {"P / Esc", "Pause"}, {"M", "Suara on/off"},
    };
    /** Kontrol Local Multiplayer (B04). */
    private static final String[][] COOP_CONTROLS = {
        {"P1 WASD", "Gerak / tendang"}, {"P1 B / Spasi", "Pasang bomb"}, {"P1 N/E/R, Q", "Pilih / detonate"},
        {"P2 Panah/IJKL", "Gerak / tendang"}, {"P2 O / Enter", "Pasang bomb"}, {"P2 7/8/9, U", "Pilih / detonate"},
        {"P / Esc", "Pause"},
    };

    /** Area yang bisa diklik mouse, dalam koordinat dasar. */
    record Hit(Rectangle area, Key key) { }

    /** Skala dan posisi gambar dasar di dalam jendela berukuran w x h. */
    record Fit(double scale, double offsetX, double offsetY) {
        static Fit of(int w, int h) {
            double scale = Math.min(w / (double) BASE_W, h / (double) BASE_H);
            return new Fit(scale, (w - BASE_W * scale) / 2, (h - BASE_H * scale) / 2);
        }
    }

    private SceneRenderer() { }

    private static final Map<String, Font> FONTS = new ConcurrentHashMap<>();

    /** Font yang dipakai ulang, supaya tidak membuat objek Font baru setiap frame. */
    private static Font font(String family, int style, int size) {
        return FONTS.computeIfAbsent(family + "/" + style + "/" + size, k -> new Font(family, style, size));
    }

    /**
     * Tempel tile dari cache di koordinat dasar (bx, by) berukuran bs.
     * Ukuran piksel tile dihitung dari skala jendela (termasuk scaling layar
     * Windows), jadi gambar tetap tajam di layar besar dan antar tile tidak
     * ada celah.
     */
    private static void sprite(Graphics2D g, char c, int bx, int by, int bs, double pulse, boolean alt) {
        AffineTransform t = g.getTransform();
        int x0 = (int) Math.round(t.getTranslateX() + bx * t.getScaleX());
        int y0 = (int) Math.round(t.getTranslateY() + by * t.getScaleY());
        int x1 = (int) Math.round(t.getTranslateX() + (bx + bs) * t.getScaleX());
        int y1 = (int) Math.round(t.getTranslateY() + (by + bs) * t.getScaleY());
        int px = Math.max(1, Math.max(x1 - x0, y1 - y0));
        g.setTransform(new AffineTransform());
        g.drawImage(TilePainter.sprite(c, px, pulse, alt), x0, y0, x1 - x0, y1 - y0, null);
        g.setTransform(t);
    }

    /**
     * @param pulse nilai 0..1 yang berubah terhadap waktu untuk animasi kecil
     * @param hits  diisi dengan area yang bisa diklik (boleh null)
     */
    static void paint(Graphics2D g, Scene scene, int w, int h, double pulse, List<Hit> hits) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(BG);
        g.fillRect(0, 0, w, h);
        Fit fit = Fit.of(w, h);
        g.translate(fit.offsetX(), fit.offsetY());
        g.scale(fit.scale(), fit.scale());
        g.setColor(BG);
        g.fillRect(0, 0, BASE_W, BASE_H);

        switch (scene) {
            case Scene.MenuScene m -> menu(g, m, pulse, hits);
            case Scene.TextScene t -> text(g, t);
            case Scene.PlayScene p -> play(g, p, pulse);
            case Scene.PauseScene p -> pause(g, p, pulse, hits);
            case Scene.GameOverScene o -> gameOver(g, o, pulse, hits);
            case Scene.EditorScene e -> editor(g, e.view(), pulse);
        }
    }

    // ------------------------------------------------------------------
    // Menu utama dan teks
    // ------------------------------------------------------------------

    private static void menu(Graphics2D g, Scene.MenuScene m, double pulse, List<Hit> hits) {
        backdrop(g, pulse);
        pirateScene(g, pulse);
        title(g, 128);
        g.setColor(MUTED);
        centered(g, "Bantu Deeper menetralkan makhluk anomali di Nangor Falls!", BASE_W / 2, 168,
                font(Font.SANS_SERIF, Font.PLAIN, 16));

        boolean many = m.options().size() > 3;
        int step = many ? 46 : 58;
        int pw = many ? 420 : 380;
        int px = (BASE_W - pw) / 2;
        int py = many ? 182 : 200;
        int ph = 70 + m.options().size() * step + (m.message() == null ? 0 : 34);
        panel(g, px, py, pw, ph);
        g.setColor(GOLD);
        centered(g, m.title(), BASE_W / 2, py + 40, font(Font.SANS_SERIF, Font.BOLD, 20));
        int y = py + 62;
        for (Scene.Option o : m.options()) {
            button(g, px + 30, y, pw - 60, step - 12, o, false);
            addHit(hits, px + 30, y, pw - 60, step - 12, Key.of(o.key()));
            y += step;
        }
        if (m.message() != null) {
            g.setColor(DANGER);
            centered(g, m.message(), BASE_W / 2, y + 14, font(Font.SANS_SERIF, Font.BOLD, 14));
        }
        int hintY = py + ph + 26;
        if (hintY <= BASE_H - 66) {
            g.setColor(MUTED);
            centered(g, "Tekan angka pilihan atau klik tombolnya.", BASE_W / 2, hintY,
                    font(Font.SANS_SERIF, Font.PLAIN, 13));
        }
        g.setColor(MUTED);
        centered(g, "Musik: \"Island Town Afternoon\" oleh ziniyeons (niftyshelf.com/music/island-town-afternoon)  |  "
                + "'Three Sheets To The Wind' oleh Scott Buckley (CC-BY 4.0) - www.scottbuckley.com.au",
                BASE_W / 2, BASE_H - 46, font(Font.SANS_SERIF, Font.PLAIN, 10));
    }

    private static void pirateScene(Graphics2D g, double pulse) {
        int bob = (int) Math.round(pulse * 8);
        g.setColor(new Color(0x0277BD));
        g.fillRoundRect(690, 410 - bob / 2, 230, 26, 20, 20);
        figure(g, 'V', 700, 210 - bob / 2, 210, pulse);
        g.setColor(new Color(0, 0, 0, 70));
        g.fillOval(70, 422, 190, 22);
        figure(g, 'P', 60, 220 - bob, 200, pulse);
        figure(g, 'D', 40, 350, 90, pulse);
        figure(g, 'o', 215, 372, 64, pulse);
    }

    private static void figure(Graphics2D g, char c, int bx, int by, int bs, double pulse) {
        AffineTransform t = g.getTransform();
        int x0 = (int) Math.round(t.getTranslateX() + bx * t.getScaleX());
        int y0 = (int) Math.round(t.getTranslateY() + by * t.getScaleY());
        int x1 = (int) Math.round(t.getTranslateX() + (bx + bs) * t.getScaleX());
        int y1 = (int) Math.round(t.getTranslateY() + (by + bs) * t.getScaleY());
        int px = Math.max(1, Math.max(x1 - x0, y1 - y0));
        g.setTransform(new AffineTransform());
        g.drawImage(TilePainter.figure(c, px, pulse), x0, y0, x1 - x0, y1 - y0, null);
        g.setTransform(t);
    }

    private static void text(Graphics2D g, Scene.TextScene t) {
        panel(g, 60, 30, BASE_W - 120, BASE_H - 60);
        g.setColor(GOLD);
        g.setFont(font(Font.SANS_SERIF, Font.BOLD, 26));
        g.drawString(t.title(), 92, 78);
        boolean compact = t.lines().size() > 18;
        g.setFont(font(Font.MONOSPACED, Font.PLAIN, compact ? 14 : 15));
        int step = compact ? 18 : 21;
        int y = 116;
        for (String line : t.lines()) {
            boolean heading = !line.isEmpty() && !line.startsWith(" ");
            g.setColor(heading ? ACCENT : TEXT);
            g.drawString(line, 92, y);
            y += step;
        }
    }

    // ------------------------------------------------------------------
    // Permainan
    // ------------------------------------------------------------------

    private static final int HUD_LIVES_X = 260;
    private static final int HUD_SCORE_X = HUD_LIVES_X + 170;
    private static final int HUD_TIME_X = HUD_SCORE_X + 150;
    private static final int HUD_BOMB_X = HUD_TIME_X + 140;

    private static void play(Graphics2D g, Scene.PlayScene p, double pulse) {
        int rows = p.map().size();
        int cols = rows == 0 ? 0 : p.map().get(0).length();
        // Bagian yang diam (latar HUD, bayangan map, panel legenda) digambar sekali lalu di-cache.
        boolean coop = p.hud().coop();
        drawCached(g, "play:" + cols + "x" + rows + (coop ? ":coop" : ""), cg -> {
            cg.setColor(BG);
            cg.fillRect(0, 0, BASE_W, BASE_H);
            hudBackground(cg, coop);
            cg.setColor(new Color(0, 0, 0, 120));
            cg.fillRoundRect(MAP_X - 6, MAP_Y - 6, cols * TILE + 12, rows * TILE + 12, 14, 14);
            sidebar(cg, MAP_X + cols * TILE + 24, coop);
        });
        hudValues(g, p.hud());
        bossBar(g, p.hud(), MAP_X, MAP_Y + rows * TILE + 12, cols * TILE, pulse);
        for (int r = 0; r < rows; r++) {
            String line = p.map().get(r);
            for (int c = 0; c < line.length(); c++) {
                sprite(g, line.charAt(c), MAP_X + c * TILE, MAP_Y + r * TILE, TILE, pulse, (r + c) % 2 == 1);
            }
        }
    }

    private static void bossBar(Graphics2D g, Scene.Hud hud, int x, int y, int width, double pulse) {
        if (hud.bossMax() <= 0) {
            return;
        }
        int hp = Math.max(0, hud.bossHp());
        g.setFont(font(Font.SANS_SERIF, Font.BOLD, 12));
        g.setColor(new Color(0x80CBC4));
        g.drawString("LEVIATHAN", x, y + 13);
        int bx = x + 90;
        int bw = 260;
        g.setColor(new Color(0x2C3446));
        g.fillRoundRect(bx, y + 3, bw, 12, 8, 8);
        int fill = (int) Math.round(bw * hp / (double) hud.bossMax());
        g.setColor(hud.bossWeak() ? new Color(0xFFD54F) : new Color(0x26A69A));
        g.fillRoundRect(bx, y + 3, fill, 12, 8, 8);
        g.setColor(TEXT);
        g.drawString("HP " + hp + "/" + hud.bossMax(), bx + bw + 10, y + 13);
        String status;
        Color color;
        if (hp == 0) {
            status = "Boss sudah kalah!";
            color = new Color(0x69F0AE);
        } else if (hud.bossWeak()) {
            status = "LEMAH! Serang sekarang!";
            color = new Color(255, 213, 79, (int) (150 + 105 * pulse));
        } else {
            status = "Kebal - tunggu setelah Tail Splash / Tsunami";
            color = MUTED;
        }
        g.setColor(color);
        g.drawString(status, bx + bw + 90, y + 13);
    }

    private static void hudBackground(Graphics2D g, boolean coop) {
        g.setPaint(new GradientPaint(0, 0, new Color(0x1C2230), 0, 64, new Color(0x151922)));
        g.fillRect(0, 0, BASE_W, 64);
        g.setColor(PANEL_EDGE);
        g.drawLine(0, 64, BASE_W, 64);
        g.setColor(ACCENT);
        g.setFont(font(Font.SANS_SERIF, Font.BOLD, 24));
        g.drawString("NANGOR BLAST", 24, 41);
        if (!coop) {
            chipLabel(g, HUD_LIVES_X, "NYAWA");
        }
        chipLabel(g, HUD_SCORE_X, "SKOR");
        chipLabel(g, HUD_TIME_X, "WAKTU");
        chipLabel(g, HUD_BOMB_X, "BOMB");
    }

    private static void hudValues(Graphics2D g, Scene.Hud hud) {
        if (hud.coop()) {
            // B04: satu baris kecil per pemain untuk nyawa dan bomb terpilih.
            for (int p = 0; p < hud.lives().size(); p++) {
                int y = 8 + p * 26;
                g.setColor(p == 0 ? ACCENT : DANGER);
                g.setFont(font(Font.SANS_SERIF, Font.BOLD, 13));
                g.drawString("P" + (p + 1), HUD_LIVES_X - 30, y + 17);
                for (int i = 0; i < Math.max(hud.lives().get(p), 0); i++) {
                    TilePainter.heart(g, HUD_LIVES_X + i * 20 - 4, y, 22);
                }
                g.setColor(GOLD);
                g.setFont(font(Font.SANS_SERIF, Font.BOLD, 14));
                g.drawString("P" + (p + 1) + " " + hud.bombs().get(p), HUD_BOMB_X, 34 + p * 20);
            }
        } else {
            for (int i = 0; i < Math.max(hud.lives().get(0), 0); i++) {
                TilePainter.heart(g, HUD_LIVES_X + i * 26 - 4, 24, 30);
            }
            chipValue(g, HUD_BOMB_X, hud.bombs().get(0), GOLD);
        }
        chipValue(g, HUD_SCORE_X, String.valueOf(hud.score()), TEXT);
        int t = hud.secondsLeft();
        chipValue(g, HUD_TIME_X, String.format("%d:%02d", t / 60, t % 60), t <= 30 ? DANGER : TEXT);
    }

    private static void chipLabel(Graphics2D g, int x, String label) {
        g.setColor(MUTED);
        g.setFont(font(Font.SANS_SERIF, Font.BOLD, 11));
        g.drawString(label, x, 20);
    }

    private static void chipValue(Graphics2D g, int x, String value, Color color) {
        g.setColor(color);
        g.setFont(font(Font.SANS_SERIF, Font.BOLD, 22));
        g.drawString(value, x, 46);
    }

    private static final Map<String, BufferedImage> LAYERS = new ConcurrentHashMap<>();

    /**
     * Gambar lapisan statis seukuran layar dasar dari cache. Lapisan dibuat
     * ulang hanya jika ukuran jendela berubah.
     */
    private static void drawCached(Graphics2D g, String name, Consumer<Graphics2D> painter) {
        AffineTransform t = g.getTransform();
        int x0 = (int) Math.round(t.getTranslateX());
        int y0 = (int) Math.round(t.getTranslateY());
        int w = Math.max(1, (int) Math.round(t.getTranslateX() + BASE_W * t.getScaleX()) - x0);
        int h = Math.max(1, (int) Math.round(t.getTranslateY() + BASE_H * t.getScaleY()) - y0);
        String key = name + "@" + w + "x" + h;
        BufferedImage img = LAYERS.get(key);
        if (img == null) {
            if (LAYERS.size() > 8) {
                LAYERS.clear();
            }
            img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D cg = img.createGraphics();
            cg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            cg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            cg.scale(w / (double) BASE_W, h / (double) BASE_H);
            painter.accept(cg);
            cg.dispose();
            LAYERS.put(key, img);
        }
        g.setTransform(new AffineTransform());
        g.drawImage(img, x0, y0, null);
        g.setTransform(t);
    }

    private static void sidebar(Graphics2D g, int x, boolean coop) {
        double pulse = 0;
        String[][] legend = LEGEND;
        String[][] controls = CONTROLS;
        if (coop) {
            List<String[]> l = new ArrayList<>(List.of(LEGEND));
            l.add(1, new String[] {"2", "Player 2"});
            l.add(new String[] {"*", "Ledakan"});
            legend = l.toArray(String[][]::new);
            controls = COOP_CONTROLS;
        }
        int w = BASE_W - x - 24;
        panel(g, x, MAP_Y - 6, w, 452);
        g.setColor(GOLD);
        g.setFont(font(Font.SANS_SERIF, Font.BOLD, 14));
        g.drawString("LEGENDA", x + 16, MAP_Y + 18);
        g.setFont(font(Font.SANS_SERIF, Font.PLAIN, 13));
        int y = MAP_Y + 30;
        for (int i = 0; i < legend.length; i++) {
            int col = i % 2;
            int row = i / 2;
            int ix = x + 14 + col * (w / 2 - 6);
            int iy = y + row * 32;
            sprite(g, legend[i][0].charAt(0), ix, iy, 26, pulse, false);
            g.setColor(TEXT);
            g.setFont(font(Font.SANS_SERIF, Font.PLAIN, 11));
            g.drawString(legend[i][1], ix + 32, iy + 18);
        }
        y += ((legend.length + 1) / 2) * 32 + 22;
        g.setColor(GOLD);
        g.setFont(font(Font.SANS_SERIF, Font.BOLD, 14));
        g.drawString("KONTROL", x + 16, y);
        y += 20;
        for (String[] c : controls) {
            g.setColor(ACCENT);
            g.setFont(font(Font.SANS_SERIF, Font.BOLD, 12));
            g.drawString(c[0], x + 16, y);
            g.setColor(TEXT);
            g.setFont(font(Font.SANS_SERIF, Font.PLAIN, 12));
            g.drawString(c[1], x + (coop ? 128 : 118), y);
            y += 20;
        }
    }

    private static void pause(Graphics2D g, Scene.PauseScene p, double pulse, List<Hit> hits) {
        play(g, p.play(), 0);
        g.setColor(new Color(10, 12, 18, 180));
        g.fillRect(0, 0, BASE_W, BASE_H);
        int pw = 400;
        int px = (BASE_W - pw) / 2;
        int ph = 80 + p.options().size() * 56 + (p.message() == null ? 0 : 30);
        int py = (BASE_H - ph) / 2;
        panel(g, px, py, pw, ph);
        g.setColor(GOLD);
        centered(g, p.title(), BASE_W / 2, py + 40, font(Font.SANS_SERIF, Font.BOLD, 24));
        int y = py + 62;
        for (Scene.Option o : p.options()) {
            button(g, px + 30, y, pw - 60, 44, o, false);
            addHit(hits, px + 30, y, pw - 60, 44, Key.of(o.key()));
            y += 56;
        }
        if (p.message() != null) {
            g.setColor(DANGER);
            centered(g, p.message(), BASE_W / 2, y + 10, font(Font.SANS_SERIF, Font.BOLD, 13));
        }
    }

    private static void gameOver(Graphics2D g, Scene.GameOverScene o, double pulse, List<Hit> hits) {
        backdrop(g, pulse);
        title(g, 110);
        int pw = 520;
        int px = (BASE_W - pw) / 2;
        int py = 140;
        panel(g, px, py, pw, 356);
        g.setColor(o.win() ? new Color(0x69F0AE) : DANGER);
        centered(g, o.win() ? "MISI BERHASIL!" : "MISI GAGAL...", BASE_W / 2, py + 56,
                font(Font.SANS_SERIF, Font.BOLD, 34));
        g.setColor(MUTED);
        centered(g, o.win() ? "Deeper keluar dengan selamat." : o.reason(), BASE_W / 2, py + 88,
                font(Font.SANS_SERIF, Font.PLAIN, 16));

        g.setFont(font(Font.SANS_SERIF, Font.PLAIN, 16));
        int y = py + 132;
        if (o.win()) {
            row(g, px + 70, px + pw - 70, y, "Skor permainan", String.valueOf(o.finalScore() - o.winBonus()), TEXT);
            row(g, px + 70, px + pw - 70, y + 28, "Bonus nyawa & waktu", "+" + o.winBonus(), new Color(0x69F0AE));
            y += 56;
        }
        g.setColor(PANEL_EDGE);
        g.drawLine(px + 60, y + 4, px + pw - 60, y + 4);
        row(g, px + 70, px + pw - 70, y + 36, "SKOR AKHIR", String.valueOf(o.finalScore()), GOLD);
        g.setFont(font(Font.SANS_SERIF, Font.PLAIN, 16));
        if (o.newRecord()) {
            g.setColor(new Color(255, 213, 79, (int) (160 + 95 * pulse)));
            centered(g, "REKOR BARU!", BASE_W / 2, y + 66, font(Font.SANS_SERIF, Font.BOLD, 18));
        } else {
            row(g, px + 70, px + pw - 70, y + 64, "Rekor level ini", String.valueOf(o.best()), MUTED);
        }

        int bw = (pw - 140) / 2;
        Scene.Option retry = new Scene.Option('R', o.win() ? "Main lagi (R)" : "Coba lagi (R)");
        button(g, px + 50, py + 290, bw, 44, retry, true);
        addHit(hits, px + 50, py + 290, bw, 44, Key.of('r'));
        Scene.Option back = new Scene.Option('↵', "Menu utama (Enter)");
        button(g, px + pw - 50 - bw, py + 290, bw, 44, back, true);
        addHit(hits, px + pw - 50 - bw, py + 290, bw, 44, Key.special(Key.Kind.ENTER));
    }

    // ------------------------------------------------------------------
    // Map Maker (B03)
    // ------------------------------------------------------------------

    private static final int EDIT_TILE = 38;
    private static final int EDIT_Y = 78;

    private static void editor(Graphics2D g, MapMakerView v, double pulse) {
        int rows = v.rows().size();
        int cols = rows == 0 ? 0 : v.rows().get(0).length();
        g.setPaint(new GradientPaint(0, 0, new Color(0x1C2230), 0, 60, new Color(0x151922)));
        g.fillRect(0, 0, BASE_W, 60);
        g.setColor(PANEL_EDGE);
        g.drawLine(0, 60, BASE_W, 60);
        g.setColor(ACCENT);
        g.setFont(font(Font.SANS_SERIF, Font.BOLD, 24));
        g.drawString("MAP MAKER", 24, 39);
        g.setColor(MUTED);
        g.setFont(font(Font.SANS_SERIF, Font.PLAIN, 13));
        g.drawString("Kursor kolom " + (v.cursorX() + 1) + " baris " + (v.cursorY() + 1), 200, 26);
        g.setColor(GOLD);
        g.setFont(font(Font.SANS_SERIF, Font.BOLD, 15));
        g.drawString("Isi: " + v.brushLabel(), 200, 46);

        g.setColor(new Color(0, 0, 0, 120));
        g.fillRoundRect(MAP_X - 6, EDIT_Y - 6, cols * EDIT_TILE + 12, rows * EDIT_TILE + 12, 14, 14);
        for (int r = 0; r < rows; r++) {
            String line = v.rows().get(r);
            for (int c = 0; c < line.length(); c++) {
                sprite(g, line.charAt(c), MAP_X + c * EDIT_TILE, EDIT_Y + r * EDIT_TILE, EDIT_TILE, 0, (r + c) % 2 == 1);
            }
        }
        // Kursor: bingkai berdenyut dan pratinjau isi terpilih.
        int cx = MAP_X + v.cursorX() * EDIT_TILE;
        int cy = EDIT_Y + v.cursorY() * EDIT_TILE;
        g.setColor(new Color(255, 202, 40, 70 + (int) (pulse * 80)));
        g.fillRect(cx, cy, EDIT_TILE, EDIT_TILE);
        g.setColor(GOLD);
        g.setStroke(new BasicStroke(3f));
        g.drawRect(cx + 1, cy + 1, EDIT_TILE - 3, EDIT_TILE - 3);
        g.setStroke(new BasicStroke(1f));

        // Pesan status dan hasil validasi di bawah map.
        int y = EDIT_Y + rows * EDIT_TILE + 26;
        if (!v.status().isEmpty()) {
            g.setColor(v.error() ? DANGER : new Color(0x69F0AE));
            g.setFont(font(Font.SANS_SERIF, Font.BOLD, 14));
            g.drawString(v.status(), MAP_X, y);
            y += 19;
        }
        g.setColor(v.error() ? new Color(0xFF8A80) : MUTED);
        g.setFont(font(Font.SANS_SERIF, Font.PLAIN, 12));
        int room = (BASE_H - 8 - y) / 17 + 1;
        for (String d : v.details().stream().limit(Math.max(0, room)).toList()) {
            g.drawString("- " + d, MAP_X + 8, y);
            y += 17;
        }

        // Palet dan kontrol di kanan.
        int x = MAP_X + cols * EDIT_TILE + 24;
        int w = BASE_W - x - 20;
        panel(g, x, EDIT_Y - 6, w, BASE_H - EDIT_Y - 14);
        g.setColor(GOLD);
        g.setFont(font(Font.SANS_SERIF, Font.BOLD, 14));
        g.drawString("ISI (Q / E)", x + 16, EDIT_Y + 18);
        int half = (v.palette().size() + 1) / 2;
        for (int i = 0; i < v.palette().size(); i++) {
            int ix = x + 12 + (i / half) * (w / 2 - 4);
            int iy = EDIT_Y + 30 + (i % half) * 30;
            boolean selected = i == v.brushIndex();
            if (selected) {
                g.setColor(new Color(0x2C3446));
                g.fillRoundRect(ix - 4, iy - 3, w / 2 - 10, 30, 8, 8);
                g.setColor(GOLD);
                g.drawRoundRect(ix - 4, iy - 3, w / 2 - 10, 30, 8, 8);
            }
            sprite(g, v.palette().get(i), ix, iy, 24, pulse, false);
            g.setColor(selected ? GOLD : TEXT);
            g.setFont(font(Font.SANS_SERIF, selected ? Font.BOLD : Font.PLAIN, 11));
            g.drawString(shortLabel(v.labels().get(i)), ix + 30, iy + 16);
        }
        int cyText = EDIT_Y + 30 + half * 30 + 18;
        g.setColor(GOLD);
        g.setFont(font(Font.SANS_SERIF, Font.BOLD, 14));
        g.drawString("KONTROL", x + 16, cyText);
        g.setFont(font(Font.SANS_SERIF, Font.PLAIN, 12));
        g.setColor(TEXT);
        String[] help = {
            "WASD / panah : geser kursor", "Spasi / Enter : pasang isi", "X : hapus jadi lantai",
            "V : validasi   K : simpan", "L : muat map buatan", "N : map kosong   R : map bawaan",
            "Esc / P : kembali ke menu",
        };
        for (String h : help) {
            cyText += 18;
            g.drawString(h, x + 16, cyText);
        }
    }

    private static String shortLabel(String label) {
        return label.startsWith("Power-Up ") ? label.substring("Power-Up ".length()) : label;
    }

    private static void row(Graphics2D g, int left, int right, int y, String label, String value, Color color) {
        boolean big = color == GOLD;
        g.setFont(font(Font.SANS_SERIF, big ? Font.BOLD : Font.PLAIN, big ? 22 : 16));
        g.setColor(big ? GOLD : MUTED);
        g.drawString(label, left, y);
        g.setColor(color);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(value, right - fm.stringWidth(value), y);
    }

    // ------------------------------------------------------------------
    // Komponen kecil
    // ------------------------------------------------------------------

    private static void backdrop(Graphics2D g, double pulse) {
        String strip = "#D.W.S.G.E.o.*.B.+.r.X.#";
        int s = 40;
        int offset = (int) (pulse * 6);
        for (int i = 0; i < BASE_W / s + 1; i++) {
            char c = strip.charAt(i % strip.length());
            sprite(g, c, i * s, BASE_H - s + offset - 6, s, pulse, i % 2 == 1);
            sprite(g, strip.charAt((i + 7) % strip.length()), i * s, -offset - 6, s, pulse, i % 2 == 0);
        }
        g.setColor(new Color(20, 23, 31, 170));
        g.fillRect(0, 0, BASE_W, BASE_H);
    }

    private static void title(Graphics2D g, int baseline) {
        Font f = font(Font.SANS_SERIF, Font.BOLD, 64);
        g.setColor(new Color(0, 0, 0, 160));
        centered(g, "NANGOR BLAST", BASE_W / 2 + 4, baseline + 4, f);
        g.setPaint(new GradientPaint(0, baseline - 56, new Color(0xFFE082), 0, baseline, new Color(0xFF6F00)));
        centered(g, "NANGOR BLAST", BASE_W / 2, baseline, f);
    }

    private static void panel(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRoundRect(x + 4, y + 6, w, h, 18, 18);
        g.setColor(PANEL);
        g.fillRoundRect(x, y, w, h, 18, 18);
        g.setColor(PANEL_EDGE);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(x, y, w, h, 18, 18);
        g.setStroke(new BasicStroke(1f));
    }

    private static void button(Graphics2D g, int x, int y, int w, int h, Scene.Option o, boolean primary) {
        g.setPaint(new GradientPaint(x, y, primary ? new Color(0x0277BD) : new Color(0x2C3446),
                x, y + h, primary ? new Color(0x01579B) : new Color(0x232A38)));
        g.fillRoundRect(x, y, w, h, 12, 12);
        g.setColor(primary ? ACCENT : PANEL_EDGE);
        g.drawRoundRect(x, y, w, h, 12, 12);
        if (!primary) {
            g.setColor(GOLD);
            g.fillRoundRect(x + 10, y + 8, h - 16, h - 16, 8, 8);
            g.setColor(new Color(0x3E2723));
            TilePainter.drawCentered(g, String.valueOf(o.key()), x + 10, y + 8, h - 16,
                    font(Font.SANS_SERIF, Font.BOLD, 16));
        }
        g.setColor(TEXT);
        g.setFont(font(Font.SANS_SERIF, Font.BOLD, 17));
        FontMetrics fm = g.getFontMetrics();
        int tx = primary ? x + (w - fm.stringWidth(o.label())) / 2 : x + h + 4;
        g.drawString(o.label(), tx, y + (h - fm.getHeight()) / 2 + fm.getAscent());
    }

    private static void centered(Graphics2D g, String s, int cx, int baseline, Font f) {
        g.setFont(f);
        g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, baseline);
    }

    private static void addHit(List<Hit> hits, int x, int y, int w, int h, Key key) {
        if (hits != null) {
            hits.add(new Hit(new Rectangle(x, y, w, h), key));
        }
    }
}
