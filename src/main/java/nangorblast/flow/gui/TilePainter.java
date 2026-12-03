package nangorblast.flow.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Menggambar satu tile map berdasarkan simbol legenda F07.2.
 *
 * Semua bentuk digambar dengan Java2D (tanpa file gambar), jadi tidak ada
 * aset tambahan yang perlu dibawa. Satu method per jenis simbol membuat
 * mudah mengganti tampilan satu objek tanpa menyentuh yang lain.
 */
final class TilePainter {

    static final Color FLOOR = new Color(0xF0DDAE);
    static final Color FLOOR_DARK = new Color(0xE6CF99);

    /** Jumlah variasi animasi untuk tile yang bergerak (air, bomb, warning, ...). */
    static final int FRAMES = 8;
    /** Simbol yang tampilannya berubah terhadap waktu. */
    private static final String ANIMATED = "WHLBboO@*!";
    /** Simbol yang menutupi seluruh tile, sehingga tidak perlu lantai di bawahnya. */
    private static final String FULL_TILE = "#WIH*";
    private static final int MAX_CACHE = 4000;

    /**
     * Cache gambar tile yang sudah jadi. Tile digambar sekali per ukuran
     * piksel, lalu cukup ditempel setiap frame (jauh lebih ringan daripada
     * menggambar ulang bentuk dan gradasinya).
     */
    private static final Map<Long, BufferedImage> CACHE = new ConcurrentHashMap<>();

    private TilePainter() { }

    /**
     * Gambar tile yang sudah di-cache, berukuran {@code px} x {@code px} piksel.
     *
     * @param pulse nilai 0..1, dibulatkan ke salah satu dari {@link #FRAMES} frame
     * @param alt   true untuk warna lantai yang lebih gelap (pola papan catur)
     */
    static BufferedImage sprite(char c, int px, double pulse, boolean alt) {
        int frame = ANIMATED.indexOf(c) >= 0 ? (int) Math.round(Math.max(0, Math.min(1, pulse)) * (FRAMES - 1)) : 0;
        long key = ((((long) c * 8192 + px) * 16 + frame) * 2) + (alt ? 1 : 0);
        BufferedImage img = CACHE.get(key);
        if (img == null) {
            if (CACHE.size() > MAX_CACHE) {
                CACHE.clear();
            }
            img = new BufferedImage(px, px, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            paint(g, c, 0, 0, px, frame / (double) (FRAMES - 1), alt);
            g.dispose();
            CACHE.put(key, img);
        }
        return img;
    }

    /**
     * Gambar langsung (tanpa cache) satu tile di (x, y) berukuran s.
     *
     * @param pulse nilai 0..1 yang berubah terhadap waktu, untuk efek berkedip
     * @param alt   true untuk warna lantai yang lebih gelap
     */
    static BufferedImage figure(char c, int px, double pulse) {
        int frame = ANIMATED.indexOf(c) >= 0 ? (int) Math.round(Math.max(0, Math.min(1, pulse)) * (FRAMES - 1)) : 0;
        long key = -((((long) c * 8192 + px) * 16 + frame) + 1);
        BufferedImage img = CACHE.get(key);
        if (img == null) {
            if (CACHE.size() > MAX_CACHE) {
                CACHE.clear();
            }
            img = new BufferedImage(px, px, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            shape(g, c, 0, 0, px, frame / (double) (FRAMES - 1));
            g.dispose();
            CACHE.put(key, img);
        }
        return img;
    }

    static void paint(Graphics2D g, char c, int x, int y, int s, double pulse, boolean alt) {
        if (FULL_TILE.indexOf(c) < 0) {
            floor(g, x, y, s, alt);
        }
        shape(g, c, x, y, s, pulse);
    }

    private static void shape(Graphics2D g, char c, int x, int y, int s, double pulse) {
        switch (c) {
            case '#' -> wall(g, x, y, s);
            case 'D' -> crate(g, x, y, s);
            case 'R' -> reinforced(g, x, y, s);
            case 'W' -> water(g, x, y, s, pulse);
            case 'I' -> ice(g, x, y, s);
            case 'H' -> lava(g, x, y, s, pulse);
            case 'S' -> switchButton(g, x, y, s);
            case 'G' -> gate(g, x, y, s, true);
            case 'g' -> gate(g, x, y, s, false);
            case 'L' -> laser(g, x, y, s, pulse);
            case 'X' -> exit(g, x, y, s, true);
            case 'V' -> exit(g, x, y, s, false);
            case 'P' -> player(g, x, y, s, new Color(0xD32F2F));
            case '2' -> player(g, x, y, s, new Color(0x1565C0));
            case 'E' -> enemy(g, x, y, s);
            case 'B' -> boss(g, x, y, s, pulse);
            case 'b' -> weakBoss(g, x, y, s, pulse);
            case 'o' -> bomb(g, x, y, s, pulse, new Color(0x222222), null);
            case 'O' -> bomb(g, x, y, s, pulse, new Color(0x5A1010), new Color(0xFF5A36));
            case '@' -> bomb(g, x, y, s, pulse, new Color(0x10264F), new Color(0x4FC3F7));
            case '*' -> explosion(g, x, y, s, pulse);
            case '!' -> warning(g, x, y, s, pulse);
            case '+' -> powerUp(g, x, y, s, new Color(0x2E7D32), "B+");
            case 'f' -> powerUp(g, x, y, s, new Color(0xE65100), "F+");
            case 's' -> powerUp(g, x, y, s, new Color(0x00838F), "S+");
            case 'r' -> powerUp(g, x, y, s, new Color(0x4527A0), "R");
            case 'h' -> heart(g, x, y, s);
            default -> { }
        }
    }

    // ------------------------------------------------------------------
    // Terrain dan block
    // ------------------------------------------------------------------

    static void floor(Graphics2D g, int x, int y, int s, boolean alt) {
        g.setColor(alt ? FLOOR_DARK : FLOOR);
        g.fillRect(x, y, s, s);
        g.setColor(new Color(0xC9A96B));
        int d = Math.max(1, s / 30);
        g.fillOval(x + s / 5, y + s / 4, d, d);
        g.fillOval(x + s * 3 / 4, y + s / 6, d, d);
        g.fillOval(x + s / 2, y + s * 2 / 3, d, d);
        g.fillOval(x + s / 8, y + s * 4 / 5, d, d);
        g.fillOval(x + s * 5 / 6, y + s * 3 / 4, d, d);
    }

    private static void wall(Graphics2D g, int x, int y, int s) {
        g.setPaint(new GradientPaint(x, y, new Color(0x6D6A63), x, y + s, new Color(0x3F3B36)));
        g.fillRect(x, y, s, s);
        g.setColor(new Color(0x8C877C));
        g.fillOval(x + s / 10, y + s / 10, s / 2, s * 2 / 5);
        g.fillOval(x + s / 2, y + s / 2, s * 2 / 5, s / 3);
        g.setColor(new Color(0x57534C));
        g.fillOval(x + s / 2, y + s / 8, s * 2 / 5, s / 3);
        g.fillOval(x + s / 12, y + s / 2, s * 2 / 5, s * 2 / 5);
        g.setColor(new Color(0x2E2A26));
        g.drawLine(x + s / 3, y + s / 3, x + s / 2, y + s / 2);
        g.drawLine(x + s / 2, y + s / 2, x + s / 3, y + s * 3 / 4);
        g.setColor(new Color(0x6A8F3A));
        g.fillOval(x + s / 6, y + s / 14, s / 5, s / 12 + 1);
        g.fillOval(x + s * 3 / 5, y + s / 2 - s / 14, s / 6, s / 12 + 1);
    }

    private static void crate(Graphics2D g, int x, int y, int s) {
        int left = x + s / 10;
        int w = s - s / 5;
        int lidTop = y + s / 5;
        int mid = y + s / 2;
        int bottom = y + s - s / 8;
        g.setColor(new Color(0, 0, 0, 50));
        g.fillOval(left, bottom - 3, w, 7);
        g.setColor(new Color(0x8D5524));
        g.fillRoundRect(left, lidTop, w, (mid - lidTop) + s / 12, s / 3, s / 3);
        g.setColor(new Color(0x7B4A1E));
        g.fillRect(left, mid, w, bottom - mid);
        g.setColor(new Color(0xFFD54F));
        g.fillOval(x + s / 3, y + s / 2 - s / 14, s / 10, s / 12);
        g.fillOval(x + s / 2, y + s / 2 - s / 10, s / 10, s / 12);
        g.setColor(new Color(0x4E2C0E));
        g.drawLine(left, mid, left + w, mid);
        g.setColor(new Color(0xC9A227));
        int band = Math.max(2, s / 14);
        g.fillRect(left + w / 6, lidTop + 2, band, bottom - lidTop - 2);
        g.fillRect(left + w - w / 6 - band, lidTop + 2, band, bottom - lidTop - 2);
        g.fillRect(left, bottom - band, w, band);
        g.setColor(new Color(0xFFE082));
        g.fillRoundRect(x + s / 2 - s / 12, mid - s / 16, s / 6, s / 6, 3, 3);
        g.setColor(new Color(0x3E2723));
        g.fillOval(x + s / 2 - s / 40 - 1, mid, s / 20 + 2, s / 20 + 2);
    }

    private static void reinforced(Graphics2D g, int x, int y, int s) {
        crate(g, x, y, s);
        g.setColor(new Color(0x8D99A6));
        int b = s / 6;
        g.fillRect(x + s / 12, y + s / 2 - b / 2, s - s / 6, b);
        g.setColor(new Color(0x37474F));
        for (int i = 0; i < 4; i++) {
            g.fillOval(x + s / 6 + i * s / 5, y + s / 2 - 2, 4, 4);
        }
    }

    private static void water(Graphics2D g, int x, int y, int s, double pulse) {
        g.setPaint(new GradientPaint(x, y, new Color(0x4FC3F7), x, y + s, new Color(0x0288D1)));
        g.fillRect(x, y, s, s);
        g.setColor(new Color(255, 255, 255, 140));
        g.setStroke(new BasicStroke(2f));
        int shift = (int) (pulse * s / 4);
        for (int row = 0; row < 3; row++) {
            int wy = y + s / 4 + row * s / 4;
            int wx = x + (row % 2 == 0 ? shift : s / 4 - shift);
            g.drawArc(wx, wy - 3, s / 4, 6, 0, 180);
            g.drawArc(wx + s / 4, wy - 3, s / 4, 6, 180, 180);
        }
        g.setStroke(new BasicStroke(1f));
    }

    private static void ice(Graphics2D g, int x, int y, int s) {
        g.setColor(new Color(0xD6F3FF));
        g.fillRect(x, y, s, s);
        g.setColor(new Color(0x9FD9F2));
        g.drawLine(x + 4, y + s - 6, x + s - 6, y + 4);
        g.drawLine(x + s / 3, y + s - 4, x + s - 4, y + s / 3);
    }

    private static void lava(Graphics2D g, int x, int y, int s, double pulse) {
        g.setColor(new Color(0xBF360C));
        g.fillRect(x, y, s, s);
        g.setColor(new Color(255, 160, 0, (int) (120 + 100 * pulse)));
        g.fillOval(x + s / 5, y + s / 5, s / 3, s / 4);
        g.fillOval(x + s / 2, y + s / 2, s / 3, s / 4);
    }

    private static void switchButton(Graphics2D g, int x, int y, int s) {
        g.setColor(new Color(0x5D4037));
        g.fillRoundRect(x + s / 4, y + s * 3 / 5, s / 2, s / 5, s / 10, s / 10);
        g.setColor(new Color(0x3E2723));
        g.drawRoundRect(x + s / 4, y + s * 3 / 5, s / 2, s / 5, s / 10, s / 10);
        g.setColor(new Color(0x8D6E63));
        g.setStroke(new BasicStroke(Math.max(2f, s / 14f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(x + s / 2, y + s * 7 / 10, x + s * 2 / 3, y + s / 4);
        g.setStroke(new BasicStroke(1f));
        int k = Math.max(5, s / 5);
        g.setColor(new Color(0xD32F2F));
        g.fillOval(x + s * 2 / 3 - k / 2, y + s / 4 - k / 2, k, k);
        g.setColor(new Color(0xFF8A80));
        g.fillOval(x + s * 2 / 3 - k / 4, y + s / 4 - k / 4, k / 3 + 1, k / 3 + 1);
    }

    private static void gate(Graphics2D g, int x, int y, int s, boolean closed) {
        if (closed) {
            int plank = (s - 4) / 4;
            for (int i = 0; i < 4; i++) {
                int px = x + 2 + i * plank;
                g.setColor(i % 2 == 0 ? new Color(0x8D6E63) : new Color(0x795548));
                g.fillRect(px, y + s / 10, plank - 1, s - s / 5);
                g.fillPolygon(new int[] {px, px + plank / 2, px + plank - 1},
                        new int[] {y + s / 10, y + 2, y + s / 10}, 3);
            }
            g.setColor(new Color(0x37474F));
            g.fillRect(x + 2, y + s / 4, s - 4, Math.max(2, s / 12));
            g.fillRect(x + 2, y + s * 2 / 3, s - 4, Math.max(2, s / 12));
            g.setColor(new Color(0xB0BEC5));
            for (int i = 0; i < 4; i++) {
                int rx = x + 2 + i * plank + plank / 2 - 1;
                g.fillOval(rx, y + s / 4, 3, 3);
                g.fillOval(rx, y + s * 2 / 3, 3, 3);
            }
        } else {
            g.setColor(new Color(0x6D4C41));
            g.fillRect(x + 2, y + s / 10, Math.max(3, s / 10), s - s / 5);
            g.fillRect(x + s - 2 - Math.max(3, s / 10), y + s / 10, Math.max(3, s / 10), s - s / 5);
            g.setColor(new Color(0x8D6E63, true));
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[] {4f, 4f}, 0f));
            g.drawLine(x + 4, y + s / 10, x + s - 4, y + s / 10);
            g.setStroke(new BasicStroke(1f));
        }
    }

    private static void laser(Graphics2D g, int x, int y, int s, double pulse) {
        g.setColor(new Color(255, 30, 30, (int) (120 + 120 * pulse)));
        g.fillRect(x, y + s / 2 - 3, s, 6);
    }

    private static void exit(Graphics2D g, int x, int y, int s, boolean label) {
        g.setColor(new Color(0x4FA8E0));
        g.fillRect(x, y + (int) (s * 0.8), s, s - (int) (s * 0.8));
        g.setColor(new Color(0xB3E5FC));
        g.drawArc(x + s / 10, y + (int) (s * 0.82), s / 4, s / 10, 0, 180);
        g.drawArc(x + s / 2, y + (int) (s * 0.86), s / 4, s / 10, 0, 180);
        int mastW = Math.max(2, s / 15);
        int mastX = x + s / 2 - mastW / 2;
        g.setColor(new Color(0x4E342E));
        g.fillRect(mastX, y + s / 30, mastW, (int) (s * 0.6));
        g.setColor(new Color(0xFFF8E1));
        g.fillRoundRect(x + s / 5, y + (int) (s * 0.22), s - 2 * s / 5, (int) (s * 0.32), s / 8, s / 8);
        g.setColor(new Color(0xBCAAA4));
        g.drawRoundRect(x + s / 5, y + (int) (s * 0.22), s - 2 * s / 5, (int) (s * 0.32), s / 8, s / 8);
        g.drawLine(x + s / 2, y + (int) (s * 0.22), x + s / 2, y + (int) (s * 0.54));
        int fx = mastX + mastW;
        int fy = y + s / 30;
        int fw = (int) (s * 0.3);
        int fh = (int) (s * 0.18);
        g.setColor(new Color(0x111111));
        g.fillRect(fx, fy, fw, fh);
        g.setColor(Color.WHITE);
        int cx = fx + fw / 2;
        int cy = fy + fh / 2;
        int sr = Math.max(3, fh / 2);
        g.fillOval(cx - sr / 2, cy - sr / 2 - fh / 10, sr, sr * 4 / 5 + 1);
        g.setStroke(new BasicStroke(Math.max(1f, s / 60f)));
        g.drawLine(cx - fw / 3, cy - fh / 3, cx + fw / 3, cy + fh / 3);
        g.drawLine(cx - fw / 3, cy + fh / 3, cx + fw / 3, cy - fh / 3);
        g.setStroke(new BasicStroke(1f));
        g.fillOval(cx - sr / 2, cy - sr / 2 - fh / 10, sr, sr * 4 / 5 + 1);
        g.setColor(new Color(0x111111));
        int e = Math.max(1, sr / 4);
        g.fillOval(cx - sr / 4 - e / 2, cy - fh / 6, e, e);
        g.fillOval(cx + sr / 4 - e / 2, cy - fh / 6, e, e);
        Polygon hull = new Polygon();
        hull.addPoint(x + s / 14, y + (int) (s * 0.58));
        hull.addPoint(x + s - s / 14, y + (int) (s * 0.58));
        hull.addPoint(x + s - s / 5, y + (int) (s * 0.88));
        hull.addPoint(x + s / 5, y + (int) (s * 0.88));
        g.setColor(new Color(0x6D4C41));
        g.fillPolygon(hull);
        g.setColor(new Color(0x3E2723));
        g.drawPolygon(hull);
        if (label) {
            g.setColor(new Color(0xFFCA28));
            drawCentered(g, "EXIT", x, y + (int) (s * 0.73) - s / 2, s, new Font(Font.SANS_SERIF, Font.BOLD, Math.max(8, s / 5)));
        }
    }
    private static void player(Graphics2D g, int x, int y, int s, Color stripe) {
        g.setColor(new Color(0, 0, 0, 50));
        g.fillOval(x + s / 6, y + s - s / 8 - 4, s - s / 3, 7);
        int bx = x + s / 4;
        int bw = s / 2;
        int by = y + (int) (s * 0.58);
        int bh = (int) (s * 0.32);
        g.setColor(Color.WHITE);
        g.fillRoundRect(bx, by, bw, bh, s / 6, s / 6);
        g.setColor(stripe);
        for (int i = 0; i < 3; i++) {
            g.fillRect(bx + 1, by + bh / 6 + i * bh / 3, bw - 2, Math.max(2, bh / 8));
        }
        g.setColor(new Color(0x5D4037));
        g.fillRect(bx, by + bh - bh / 4, bw, bh / 6);
        g.setColor(new Color(0xFFE0B2));
        g.fill(new Ellipse2D.Double(x + s * 0.28, y + s * 0.24, s * 0.44, s * 0.38));
        g.setColor(new Color(0x212121));
        Polygon hat = new Polygon();
        hat.addPoint(x + (int) (s * 0.14), y + (int) (s * 0.3));
        hat.addPoint(x + (int) (s * 0.3), y + (int) (s * 0.08));
        hat.addPoint(x + s / 2, y + (int) (s * 0.02));
        hat.addPoint(x + (int) (s * 0.7), y + (int) (s * 0.08));
        hat.addPoint(x + (int) (s * 0.86), y + (int) (s * 0.3));
        hat.addPoint(x + s / 2, y + (int) (s * 0.24));
        g.fillPolygon(hat);
        g.setColor(new Color(0xFFCA28));
        g.drawPolyline(new int[] {x + (int) (s * 0.14), x + s / 2, x + (int) (s * 0.86)},
                new int[] {y + (int) (s * 0.3), y + (int) (s * 0.24), y + (int) (s * 0.3)}, 3);
        g.setColor(Color.WHITE);
        int sk = Math.max(3, s / 9);
        g.fillOval(x + s / 2 - sk / 2, y + (int) (s * 0.1), sk, sk);
        g.setColor(new Color(0x212121));
        g.drawLine(x + (int) (s * 0.3), y + (int) (s * 0.34), x + (int) (s * 0.7), y + (int) (s * 0.44));
        g.fillOval(x + (int) (s * 0.34), y + (int) (s * 0.36), s / 7, s / 9);
        g.fillOval(x + (int) (s * 0.56), y + (int) (s * 0.4), s / 12 + 1, s / 10 + 1);
        g.drawArc(x + (int) (s * 0.4), y + (int) (s * 0.44), s / 5, s / 10, 200, 140);
    }

    private static void enemy(Graphics2D g, int x, int y, int s) {
        g.setColor(new Color(0, 0, 0, 50));
        g.fillOval(x + s / 6, y + s - s / 8 - 4, s - s / 3, 7);
        g.setColor(new Color(0xB0BEC5));
        g.setStroke(new BasicStroke(Math.max(2f, s / 18f)));
        g.drawLine(x + (int) (s * 0.78), y + (int) (s * 0.82), x + (int) (s * 0.9), y + (int) (s * 0.4));
        g.setStroke(new BasicStroke(1f));
        g.setColor(new Color(0x5D4037));
        g.fillRect(x + (int) (s * 0.72), y + (int) (s * 0.78), s / 7, s / 16 + 1);
        g.setColor(new Color(0x37474F));
        g.fillRoundRect(x + s / 4, y + (int) (s * 0.58), s / 2, (int) (s * 0.32), s / 6, s / 6);
        g.setColor(new Color(0x263238));
        g.fillRect(x + s / 2 - 1, y + (int) (s * 0.58), 3, (int) (s * 0.32));
        g.setColor(new Color(0xD7A27A));
        g.fill(new Ellipse2D.Double(x + s * 0.28, y + s * 0.22, s * 0.44, s * 0.4));
        g.setColor(new Color(0x3E2723));
        g.fillArc(x + (int) (s * 0.28), y + (int) (s * 0.36), (int) (s * 0.44), (int) (s * 0.34), 180, 180);
        g.setColor(new Color(0x8E0000));
        g.fillArc(x + (int) (s * 0.26), y + (int) (s * 0.14), (int) (s * 0.48), (int) (s * 0.24), 0, 180);
        g.fillPolygon(new int[] {x + (int) (s * 0.72), x + (int) (s * 0.86), x + (int) (s * 0.82)},
                new int[] {y + (int) (s * 0.24), y + (int) (s * 0.2), y + (int) (s * 0.34)}, 3);
        g.setColor(Color.WHITE);
        int ew = Math.max(3, s / 9);
        g.fillOval(x + (int) (s * 0.36), y + (int) (s * 0.34), ew, ew);
        g.fillOval(x + (int) (s * 0.54), y + (int) (s * 0.34), ew, ew);
        g.setColor(new Color(0xFF1744));
        g.fillOval(x + (int) (s * 0.36) + ew / 4, y + (int) (s * 0.34) + ew / 4, ew / 2 + 1, ew / 2 + 1);
        g.fillOval(x + (int) (s * 0.54) + ew / 4, y + (int) (s * 0.34) + ew / 4, ew / 2 + 1, ew / 2 + 1);
        g.setColor(new Color(0x1B0000));
        g.setStroke(new BasicStroke(Math.max(1.5f, s / 30f)));
        g.drawLine(x + (int) (s * 0.33), y + (int) (s * 0.3), x + (int) (s * 0.46), y + (int) (s * 0.35));
        g.drawLine(x + (int) (s * 0.67), y + (int) (s * 0.3), x + (int) (s * 0.54), y + (int) (s * 0.35));
        g.setStroke(new BasicStroke(1f));
        g.setColor(Color.WHITE);
        g.fillRect(x + (int) (s * 0.44), y + (int) (s * 0.5), s / 10, s / 20 + 1);
    }

    private static void boss(Graphics2D g, int x, int y, int s, double pulse) {
        int glow = (int) (s * 0.08 * pulse);
        g.setColor(new Color(0, 150, 136, 70));
        g.fillOval(x - glow, y - glow, s + 2 * glow, s + 2 * glow);
        g.setColor(new Color(0x0277BD));
        g.fillRect(x, y + (int) (s * 0.8), s, s - (int) (s * 0.8));
        g.setStroke(new BasicStroke(Math.max(4f, s / 7f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x00695C));
        g.drawArc(x + s / 12, y + (int) (s * 0.55), s / 3, s / 3, 0, 180);
        g.drawArc(x + s * 2 / 3 - s / 12, y + (int) (s * 0.6), s / 3, s / 3, 0, 180);
        g.setStroke(new BasicStroke(1f));
        g.setPaint(new GradientPaint(x, y, new Color(0x26A69A), x, y + s, new Color(0x004D40)));
        g.fill(new RoundRectangle2D.Double(x + s * 0.22, y + s * 0.16, s * 0.56, s * 0.66, s * 0.4, s * 0.4));
        g.setColor(new Color(0x80CBC4));
        for (int i = 0; i < 3; i++) {
            int fx = x + s / 3 + i * s / 9;
            g.fillPolygon(new int[] {fx, fx + s / 18, fx + s / 9}, new int[] {y + s / 5, y + s / 30, y + s / 5}, 3);
        }
        g.setColor(new Color(0xB2DFDB));
        g.fill(new Ellipse2D.Double(x + s * 0.32, y + s * 0.6, s * 0.36, s * 0.18));
        eyes(g, x, y - s / 12, s, new Color(0xFFEB3B));
        g.setColor(Color.WHITE);
        for (int i = 0; i < 4; i++) {
            int tx = x + s / 3 + i * s / 12;
            g.fillPolygon(new int[] {tx, tx + s / 24, tx + s / 12}, new int[] {y + (int) (s * 0.62), y + (int) (s * 0.7), y + (int) (s * 0.62)}, 3);
        }
    }

    private static void weakBoss(Graphics2D g, int x, int y, int s, double pulse) {
        boss(g, x, y, s, pulse);
        g.setColor(new Color(255, 213, 79, (int) (90 + 120 * pulse)));
        g.setStroke(new BasicStroke(Math.max(2f, s / 16f)));
        g.drawOval(x + s / 12, y + s / 12, s - s / 6, s - s / 6);
        g.setStroke(new BasicStroke(1f));
        g.setColor(new Color(0xFFEB3B));
        int r = Math.max(2, s / 14);
        for (int i = 0; i < 3; i++) {
            double a = pulse * Math.PI * 2 / 3 + i * Math.PI * 2 / 3;
            int sx = x + s / 2 + (int) (Math.cos(a) * s * 0.32) - r;
            int sy = y + s / 7 + (int) (Math.sin(a) * s * 0.08) - r;
            g.fillOval(sx, sy, 2 * r, 2 * r);
        }
    }

    private static void eyes(Graphics2D g, int x, int y, int s, Color color) {
        int ew = Math.max(4, s / 6);
        g.setColor(Color.WHITE);
        g.fillOval(x + s / 2 - ew - 2, y + (int) (s * 0.42), ew, ew);
        g.fillOval(x + s / 2 + 2, y + (int) (s * 0.42), ew, ew);
        g.setColor(color);
        g.fillOval(x + s / 2 - ew + ew / 4 - 2, y + (int) (s * 0.42) + ew / 4, ew / 2, ew / 2);
        g.fillOval(x + s / 2 + 2 + ew / 4, y + (int) (s * 0.42) + ew / 4, ew / 2, ew / 2);
    }

    private static void bomb(Graphics2D g, int x, int y, int s, double pulse, Color body, Color ring) {
        int r = (int) (s * 0.62);
        int bx = x + (s - r) / 2;
        int by = y + (s - r) / 2 + s / 12;
        if (ring != null) {
            g.setColor(new Color(ring.getRed(), ring.getGreen(), ring.getBlue(), (int) (90 + 120 * pulse)));
            g.setStroke(new BasicStroke(3f));
            g.drawOval(bx - 4, by - 4, r + 8, r + 8);
            g.setStroke(new BasicStroke(1f));
        }
        g.setColor(body);
        g.fillOval(bx, by, r, r);
        g.setColor(new Color(255, 255, 255, 90));
        g.fillOval(bx + r / 5, by + r / 6, r / 4, r / 5);
        g.setColor(new Color(0x6D4C41));
        g.setStroke(new BasicStroke(2.5f));
        g.drawArc(x + s / 2 - 2, y + s / 12, s / 4, s / 4, 180, -120);
        g.setStroke(new BasicStroke(1f));
        g.setColor(pulse > 0.5 ? new Color(0xFFEB3B) : new Color(0xFF6F00));
        g.fillOval(x + s / 2 + s / 6, y + s / 12 - 2, s / 8, s / 8);
    }

    private static void explosion(Graphics2D g, int x, int y, int s, double pulse) {
        g.setColor(new Color(0xFF6F00));
        g.fillRect(x, y, s, s);
        int grow = (int) (s * 0.1 * pulse);
        g.setColor(new Color(0xFFB300));
        g.fillOval(x + s / 8 - grow, y + s / 8 - grow, s * 3 / 4 + 2 * grow, s * 3 / 4 + 2 * grow);
        g.setColor(new Color(0xFFF59D));
        g.fillOval(x + s / 3, y + s / 3, s / 3, s / 3);
    }

    private static void warning(Graphics2D g, int x, int y, int s, double pulse) {
        g.setColor(new Color(255, 213, 0, (int) (90 + 130 * pulse)));
        g.fillRect(x, y, s, s);
        g.setColor(new Color(0xB71C1C));
        g.setStroke(new BasicStroke(2f));
        g.drawRect(x + 1, y + 1, s - 3, s - 3);
        g.setStroke(new BasicStroke(1f));
        drawCentered(g, "!", x, y, s, new Font(Font.SANS_SERIF, Font.BOLD, s * 2 / 3));
    }

    private static void powerUp(Graphics2D g, int x, int y, int s, Color color, String label) {
        int m = s / 6;
        g.setColor(new Color(0, 0, 0, 60));
        g.fillRoundRect(x + m + 2, y + m + 3, s - 2 * m, s - 2 * m, 10, 10);
        g.setColor(color);
        g.fillRoundRect(x + m, y + m, s - 2 * m, s - 2 * m, 10, 10);
        g.setColor(Color.WHITE);
        g.drawRoundRect(x + m, y + m, s - 2 * m, s - 2 * m, 10, 10);
        drawCentered(g, label, x, y, s, new Font(Font.SANS_SERIF, Font.BOLD, s / 3));
    }

    static void heart(Graphics2D g, int x, int y, int s) {
        int m = s / 5;
        int w = s - 2 * m;
        g.setColor(new Color(0xE91E63));
        g.fillOval(x + m, y + m, w / 2 + 2, w / 2 + 2);
        g.fillOval(x + m + w / 2 - 2, y + m, w / 2 + 2, w / 2 + 2);
        g.fillPolygon(new int[] {x + m + 1, x + s / 2, x + s - m - 1},
                new int[] {y + m + w / 3, y + s - m, y + m + w / 3}, 3);
    }

    /** Tulis teks di tengah kotak (x, y, s, s), dengan warna yang sedang aktif. */
    static void drawCentered(Graphics2D g, String text, int x, int y, int s, Font font) {
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (s - fm.stringWidth(text)) / 2;
        int ty = y + (s - fm.getHeight()) / 2 + fm.getAscent();
        if (!g.getColor().equals(Color.WHITE) && g.getColor().getAlpha() == 255) {
            g.drawString(text, tx, ty);
            return;
        }
        Color c = g.getColor();
        g.setColor(new Color(0, 0, 0, 120));
        g.drawString(text, tx + 1, ty + 1);
        g.setColor(c);
        g.drawString(text, tx, ty);
    }
}
