package nangorblast.map.render;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import nangorblast.map.GameMap;

/**
 * Menyusun tampilan map (F09.3 Print Map): simbol terrain dan block dari
 * {@link GameMap}, lalu sprite entitas dan efek ditumpuk sesuai
 * {@link SpriteLayer}.
 *
 * Renderer bersifat read-only: hanya memanggil method query GameMap dan
 * membaca salinan sprite. Tidak ada timer, skor, damage, gerakan, atau input
 * yang diproses di sini.
 *
 * Integrasi dengan tampilan Lanterna milik F09: {@code LanternaScreen}
 * menggambar {@code GameWorld.mapLines()} setiap tick, jadi GameWorld cukup:
 * <pre>
 *   public List&lt;String&gt; mapLines() {
 *       return renderer.render(map, buildSprites());
 *   }
 * </pre>
 * Lanterna sudah memakai double buffer dan hanya mengirim karakter yang
 * berubah ke terminal, jadi output tidak menumpuk.
 */
public class MapRenderer {

    /** Baris map sesuai kondisi sekarang, satu String per baris (14 karakter). */
    public List<String> render(GameMap map, SpriteBatch batch) {
        char[][] grid = map.snapshotSymbols();
        List<Sprite> ordered = new ArrayList<>(batch.sprites());
        // Sort stabil: lapisan bawah dulu, lapisan atas menimpa.
        ordered.sort(Comparator.comparing(Sprite::layer));
        for (Sprite s : ordered) {
            if (map.inBounds(s.position())) {
                grid[s.position().y()][s.position().x()] = s.symbol();
            }
        }
        List<String> lines = new ArrayList<>(grid.length);
        for (char[] row : grid) {
            lines.add(new String(row));
        }
        return lines;
    }

    /** Map tanpa entitas apa pun. */
    public List<String> render(GameMap map) {
        return render(map, new SpriteBatch());
    }

    /**
     * Versi bergaris dengan nomor kolom/baris seperti layout di spesifikasi.
     * Dipakai untuk output teks biasa (MapCheck, log, laporan test).
     */
    public String toGridText(List<String> lines) {
        StringBuilder sb = new StringBuilder("    ");
        int width = lines.isEmpty() ? 0 : lines.get(0).length();
        for (int x = 1; x <= width; x++) {
            sb.append(String.format("%3d", x));
        }
        sb.append(System.lineSeparator());
        String border = "    +" + "--+".repeat(width);
        sb.append(border).append(System.lineSeparator());
        for (int y = 0; y < lines.size(); y++) {
            sb.append(String.format("%3d |", y + 1));
            for (char c : lines.get(y).toCharArray()) {
                sb.append(' ').append(c).append('|');
            }
            sb.append(System.lineSeparator()).append(border).append(System.lineSeparator());
        }
        return sb.toString();
    }
}
