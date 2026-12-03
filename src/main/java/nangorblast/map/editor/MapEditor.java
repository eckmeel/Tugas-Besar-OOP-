package nangorblast.map.editor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.map.GameMap;
import nangorblast.map.MapBlueprint;
import nangorblast.map.MapLoader;
import nangorblast.map.MapTheme;
import nangorblast.map.exception.MapLoadException;
import nangorblast.map.validation.MapValidator;
import nangorblast.map.validation.ValidationReport;

/**
 * Model Map Maker (bonus B03): grid 14 x 10 yang bisa diubah tile per tile,
 * divalidasi dengan aturan F00.3 yang sama persis dengan map bawaan, lalu
 * disimpan dan dimuat sebagai file layout biasa.
 *
 * Kelas ini tidak tahu soal keyboard atau layar (bagian Model pada MVC).
 * Input dan tampilan diurus {@code nangorblast.flow.MapMakerSession}.
 */
public class MapEditor {

    /** Lokasi map buatan pemain, relatif terhadap folder root repository. */
    public static final Path CUSTOM_MAP = Path.of("config", "maps", "custom.txt");

    public static final int WIDTH = GameMap.WIDTH;
    public static final int HEIGHT = GameMap.HEIGHT;

    private final MapTheme theme;
    private final char[][] grid = new char[HEIGHT][WIDTH];
    private final List<Brush> palette;
    private Position cursor = new Position(1, 1);
    private int brushIndex;
    private boolean dirty;

    public MapEditor(MapTheme theme) {
        this.theme = Objects.requireNonNull(theme);
        this.palette = Brush.paletteFor(theme);
        clear();
    }

    // ------------------------------------------------------------------
    // Isi map
    // ------------------------------------------------------------------

    /** Map kosong: dinding di pinggir, lantai di dalam. */
    public final void clear() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                boolean edge = x == 0 || y == 0 || x == WIDTH - 1 || y == HEIGHT - 1;
                grid[y][x] = edge ? Brush.WALL.symbol() : Brush.FLOOR.symbol();
            }
        }
        dirty = true;
    }

    /** Muat map bawaan tipe map ini (misalnya layout Blue Resort dari spesifikasi). */
    public void loadDefault() throws MapLoadException {
        load(theme.layoutPath());
    }

    /**
     * Muat file layout. Isi yang lebih kecil dari 14 x 10 ditambal lantai,
     * yang lebih besar dipotong, supaya file rusak pun tetap bisa diperbaiki
     * di editor.
     */
    public void load(Path file) throws MapLoadException {
        MapBlueprint blueprint = MapLoader.read(file, theme);
        setRows(blueprint.layoutLines());
        dirty = false;
    }

    void setRows(List<String> rows) {
        for (int y = 0; y < HEIGHT; y++) {
            String row = y < rows.size() ? rows.get(y) : "";
            for (int x = 0; x < WIDTH; x++) {
                grid[y][x] = x < row.length() ? row.charAt(x) : Brush.FLOOR.symbol();
            }
        }
    }

    /** Simpan sebagai file layout yang bisa dibaca {@link MapLoader}. */
    public void save(Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(MapLoader.COMMENT_PREFIX + " Nangor Blast - map buatan Map Maker (bonus B03)");
        lines.add(MapLoader.COMMENT_PREFIX + " Tipe map: " + theme.displayName() + ", " + WIDTH + " kolom x " + HEIGHT + " baris");
        lines.addAll(rows());
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
        dirty = false;
    }

    /** Validasi F00.3 lengkap, termasuk apakah map bisa diselesaikan. */
    public ValidationReport validate() {
        return MapValidator.validate(MapBlueprint.fromLayout(rows(), theme));
    }

    public List<String> rows() {
        return Arrays.stream(grid).map(String::new).toList();
    }

    public char symbolAt(Position p) {
        return grid[p.y()][p.x()];
    }

    // ------------------------------------------------------------------
    // Kursor dan brush
    // ------------------------------------------------------------------

    /** Geser kursor; kursor tidak bisa keluar dari map. */
    public void moveCursor(Direction d) {
        Position next = cursor.translate(d);
        if (next.x() >= 0 && next.y() >= 0 && next.x() < WIDTH && next.y() < HEIGHT) {
            cursor = next;
        }
    }

    public void nextBrush() {
        brushIndex = (brushIndex + 1) % palette.size();
    }

    public void previousBrush() {
        brushIndex = (brushIndex - 1 + palette.size()) % palette.size();
    }

    /**
     * Pasang brush di kursor. Brush yang hanya boleh ada satu (Player, Boss,
     * pintu keluar) dipindahkan: yang lama diganti lantai.
     */
    public void paint() {
        Brush brush = getBrush();
        if (brush.isUnique()) {
            for (char[] row : grid) {
                for (int x = 0; x < row.length; x++) {
                    if (row[x] == brush.symbol()) {
                        row[x] = Brush.FLOOR.symbol();
                    }
                }
            }
        }
        grid[cursor.y()][cursor.x()] = brush.symbol();
        dirty = true;
    }

    /** Ganti tile di kursor menjadi lantai. */
    public void erase() {
        grid[cursor.y()][cursor.x()] = Brush.FLOOR.symbol();
        dirty = true;
    }

    public Position getCursor() {
        return cursor;
    }

    public Brush getBrush() {
        return palette.get(brushIndex);
    }

    public List<Brush> getPalette() {
        return palette;
    }

    public int getBrushIndex() {
        return brushIndex;
    }

    /** True jika ada perubahan yang belum disimpan. */
    public boolean isDirty() {
        return dirty;
    }

    public MapTheme getTheme() {
        return theme;
    }
}
