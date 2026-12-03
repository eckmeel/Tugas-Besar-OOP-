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

    static final Color FLOOR = new Color(0xE9DFC4);
    static final Color FLOOR_DARK = new Color(0xDDD1B2);

    /** Jumlah variasi animasi untuk tile yang bergerak (air, bomb, warning, ...). */
    static final int FRAMES = 8;
    /** Simbol yang tampilannya berubah terhadap waktu. */
    private static final String ANIMATED = "WHLBoO@*!";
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
    static void paint(Graphics2D g, char c, int x, int y, int s, double pulse, boolean alt) {
        if (FULL_TILE.indexOf(c) < 0) {
            floor(g, x, y, s, alt);
        }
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
            case 'X' -> exit(g, x, y, s);
            case 'P' -> player(g, x, y, s, new Color(0x1565C0));
            case '2' -> player(g, x, y, s, new Color(0xC62828));
            case 'E' -> enemy(g, x, y, s);
            case 'B' -> boss(g, x, y, s, pulse);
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
    }

    private static void wall(Graphics2D g, int x, int y, int s) {
        g.setPaint(new GradientPaint(x, y, new Color(0x6B6F7A), x, y + s, new Color(0x3E424B)));
        g.fillRect(x, y, s, s);
        g.setColor(new Color(0x8A8F9C));
        g.drawLine(x, y, x + s - 1, y);
        g.drawLine(x, y, x, y + s - 1);
        g.setColor(new Color(0x2A2D33));
        g.drawLine(x, y + s - 1, x + s - 1, y + s - 1);
        g.drawLine(x + s - 1, y, x + s - 1, y + s - 1);
        g.setColor(new Color(0x55,0x59,0x63));
        g.drawLine(x + 2, y + s / 2, x + s - 3, y + s / 2);
        g.drawLine(x + s / 2, y + 2, x + s / 2, y + s / 2);
        g.drawLine(x + s / 4, y + s / 2, x + s / 4, y + s - 3);
        g.drawLine(x + 3 * s / 4, y + s / 2, x + 3 * s / 4, y + s - 3);
    }

    private static void crate(Graphics2D g, int x, int y, int s) {
        int m = s / 12;
        g.setColor(new Color(0xB07A3E));
        g.fillRoundRect(x + m, y + m, s - 2 * m, s - 2 * m, 6, 6);
        g.setColor(new Color(0x7A4E22));
        g.setStroke(new BasicStroke(Math.max(2f, s / 16f)));
        g.drawRoundRect(x + m, y + m, s - 2 * m, s - 2 * m, 6, 6);
        g.drawLine(x + m + 2, y + m + 2, x + s - m - 2, y + s - m - 2);
        g.drawLine(x + s - m - 2, y + m + 2, x + m + 2, y + s - m - 2);
        g.setStroke(new BasicStroke(1f));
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
        int r = s / 2;
        g.setColor(new Color(0x5D4037));
        g.fillOval(x + (s - r) / 2 - 2, y + (s - r) / 2 + 2, r + 4, r + 4);
        g.setColor(new Color(0xFFCA28));
        g.fillOval(x + (s - r) / 2, y + (s - r) / 2, r, r);
        g.setColor(new Color(0xFFF59D));
        g.fillOval(x + (s - r) / 2 + r / 5, y + (s - r) / 2 + r / 5, r / 3, r / 3);
    }

    private static void gate(Graphics2D g, int x, int y, int s, boolean closed) {
        if (closed) {
            g.setColor(new Color(0x37474F));
            g.fillRect(x + 2, y + s / 8, s - 4, s / 10);
            g.fillRect(x + 2, y + s - s / 8 - s / 10, s - 4, s / 10);
            g.setColor(new Color(0x546E7A));
            for (int i = 0; i < 4; i++) {
                g.fillRect(x + s / 8 + i * s / 4 - 2, y + s / 10, s / 10, s - s / 5);
            }
        } else {
            g.setColor(new Color(0x90A4AE));
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[] {4f, 4f}, 0f));
            g.drawRect(x + 3, y + 3, s - 7, s - 7);
            g.setStroke(new BasicStroke(1f));
        }
    }

    private static void laser(Graphics2D g, int x, int y, int s, double pulse) {
        g.setColor(new Color(255, 30, 30, (int) (120 + 120 * pulse)));
        g.fillRect(x, y + s / 2 - 3, s, 6);
    }

    private static void exit(Graphics2D g, int x, int y, int s) {
        int m = s / 8;
        g.setColor(new Color(0x1B5E20));
        g.fillRoundRect(x + m, y + m, s - 2 * m, s - m, s / 2, s / 2);
        g.setColor(new Color(0x0D2E10));
        g.fillRoundRect(x + 2 * m, y + 2 * m, s - 4 * m, s - 2 * m, s / 3, s / 3);
        g.setColor(new Color(0xA5D6A7));
        drawCentered(g, "EXIT", x, y + s / 2 - s / 8, s, new Font(Font.SANS_SERIF, Font.BOLD, Math.max(9, s / 5)));
    }

    // ------------------------------------------------------------------
    // Entitas
    // ------------------------------------------------------------------

    /** Deeper; Player 2 pada Local Multiplayer (B04) memakai baju merah. */
    private static void player(Graphics2D g, int x, int y, int s, Color shirt) {
        int m = s / 8;
        g.setColor(new Color(0, 0, 0, 50));
        g.fillOval(x + m + 2, y + s - m - 6, s - 2 * m - 4, 8);
        g.setColor(shirt);
        g.fillRoundRect(x + m + s / 8, y + s / 2, s - 2 * m - s / 4, s / 2 - m, 10, 10);
        g.setColor(new Color(0xFFE0B2));
        g.fill(new Ellipse2D.Double(x + s * 0.25, y + s * 0.12, s * 0.5, s * 0.46));
        g.setColor(new Color(0xF9A825));
        g.fillArc((int) (x + s * 0.22), (int) (y + s * 0.08), (int) (s * 0.56), (int) (s * 0.3), 0, 180);
        g.setColor(Color.BLACK);
        g.fillOval((int) (x + s * 0.37), (int) (y + s * 0.32), s / 12 + 1, s / 10 + 1);
        g.fillOval((int) (x + s * 0.56), (int) (y + s * 0.32), s / 12 + 1, s / 10 + 1);
    }

    private static void enemy(Graphics2D g, int x, int y, int s) {
        int m = s / 7;
        g.setColor(new Color(0, 0, 0, 50));
        g.fillOval(x + m, y + s - m - 4, s - 2 * m, 7);
        Polygon body = new Polygon();
        body.addPoint(x + m, y + s - m);
        body.addPoint(x + m, y + s / 2);
        body.addPoint(x + s / 2, y + m);
        body.addPoint(x + s - m, y + s / 2);
        body.addPoint(x + s - m, y + s - m);
        body.addPoint(x + s - m - s / 8, y + s - m - s / 10);
        body.addPoint(x + s / 2, y + s - m);
        body.addPoint(x + m + s / 8, y + s - m - s / 10);
        g.setColor(new Color(0xC62828));
        g.fillPolygon(body);
        g.setColor(new Color(0x7F0000));
        g.drawPolygon(body);
        eyes(g, x, y, s, new Color(0xFFEB3B));
    }

    private static void boss(Graphics2D g, int x, int y, int s, double pulse) {
        int glow = (int) (s * 0.08 * pulse);
        g.setColor(new Color(156, 39, 176, 70));
        g.fillOval(x - glow, y - glow, s + 2 * glow, s + 2 * glow);
        g.setPaint(new GradientPaint(x, y, new Color(0x7B1FA2), x, y + s, new Color(0x311B92)));
        g.fill(new RoundRectangle2D.Double(x + s * 0.08, y + s * 0.2, s * 0.84, s * 0.74, s * 0.4, s * 0.4));
        g.setColor(new Color(0xE1BEE7));
        Polygon hornL = new Polygon(new int[] {x + s / 5, x + s / 3, x + s / 8},
                new int[] {y + s / 4, y + s / 4, y}, 3);
        Polygon hornR = new Polygon(new int[] {x + s - s / 5, x + s - s / 3, x + s - s / 8},
                new int[] {y + s / 4, y + s / 4, y}, 3);
        g.fillPolygon(hornL);
        g.fillPolygon(hornR);
        eyes(g, x, y + s / 10, s, new Color(0xFF1744));
        g.setColor(new Color(0xFFFFFF));
        for (int i = 0; i < 4; i++) {
            int tx = x + s / 3 + i * s / 10;
            g.fillPolygon(new int[] {tx, tx + s / 20, tx + s / 10}, new int[] {y + (int) (s * 0.72), y + (int) (s * 0.8), y + (int) (s * 0.72)}, 3);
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
