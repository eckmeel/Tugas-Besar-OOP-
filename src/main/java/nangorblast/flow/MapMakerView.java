package nangorblast.flow;

import java.util.ArrayList;
import java.util.List;

/**
 * Snapshot tampilan Map Maker (B03) yang immutable, supaya layar CLI maupun
 * GUI cukup menggambar isinya tanpa memegang objek editor.
 *
 * @param rows      isi map per baris (simbol legenda F07.2)
 * @param cursorX   kolom kursor, 0-based
 * @param cursorY   baris kursor, 0-based
 * @param palette   simbol seluruh brush, urut sesuai Q/E
 * @param labels    nama seluruh brush, sejajar dengan {@code palette}
 * @param brushIndex indeks brush yang sedang dipilih
 * @param status    pesan hasil aksi terakhir (boleh kosong)
 * @param details   rincian, misalnya daftar kesalahan validasi
 * @param error     true jika status adalah pesan kesalahan
 */
public record MapMakerView(List<String> rows, int cursorX, int cursorY, List<Character> palette,
                           List<String> labels, int brushIndex, String status, List<String> details,
                           boolean error) {

    public static final List<String> CONTROLS = List.of(
            "WASD/panah  geser kursor     Q/E      ganti isi",
            "Spasi/Enter pasang           X        hapus (lantai)",
            "V validasi   K simpan   L muat map buatan",
            "N map kosong   R map bawaan   Esc/P kembali ke menu");

    public MapMakerView {
        rows = List.copyOf(rows);
        palette = List.copyOf(palette);
        labels = List.copyOf(labels);
        details = List.copyOf(details);
    }

    public char brush() {
        return palette.get(brushIndex);
    }

    public String brushLabel() {
        return labels.get(brushIndex);
    }

    /**
     * Versi teks untuk layar yang hanya bisa menampilkan teks: setiap tile
     * diberi jarak, dan tile di bawah kursor diapit tanda kurung siku.
     */
    public List<String> asText() {
        List<String> out = new ArrayList<>();
        for (int y = 0; y < rows.size(); y++) {
            StringBuilder sb = new StringBuilder("  ");
            String row = rows.get(y);
            for (int x = 0; x < row.length(); x++) {
                boolean here = x == cursorX && y == cursorY;
                sb.append(here ? '[' : ' ').append(row.charAt(x)).append(here ? ']' : ' ');
            }
            out.add(sb.toString());
        }
        out.add("");
        out.add("Isi terpilih: " + brush() + "  " + brushLabel()
                + "   (kursor kolom " + (cursorX + 1) + " baris " + (cursorY + 1) + ")");
        if (!status.isEmpty()) {
            out.add((error ? "[!] " : "") + status);
        }
        details.stream().limit(3).forEach(d -> out.add("  - " + d));
        out.add("");
        out.addAll(CONTROLS);
        return out;
    }
}
