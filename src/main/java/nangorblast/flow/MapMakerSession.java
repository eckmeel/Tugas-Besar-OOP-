package nangorblast.flow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Logger;

import nangorblast.common.Direction;
import nangorblast.map.editor.Brush;
import nangorblast.map.editor.MapEditor;
import nangorblast.map.exception.MapLoadException;
import nangorblast.map.validation.ValidationReport;

/**
 * Layar Map Maker (bonus B03): membaca tombol, mengubah {@link MapEditor},
 * lalu menggambar ulang lewat {@link GameScreen#drawMapMaker}. Bagian
 * Controller pada MVC; berjalan di thread main seperti menu utama.
 *
 * Map yang disimpan baru bisa dimainkan jika lolos validasi F00.3 yang sama
 * dengan map bawaan (dicek ulang saat permainan dimulai).
 */
public class MapMakerSession {

    private static final Logger LOG = Logger.getLogger(MapMakerSession.class.getName());

    private final GameScreen screen;
    private final MapEditor editor;
    private final Path file;

    private String status = "";
    private List<String> details = List.of();
    private boolean error;

    public MapMakerSession(GameScreen screen, MapEditor editor, Path file) {
        this.screen = screen;
        this.editor = editor;
        this.file = file;
    }

    /**
     * Jalankan editor sampai pemain kembali ke menu.
     *
     * @return false jika jendela ditutup sehingga program harus berhenti
     */
    public boolean run() {
        info("Pilih isi dengan Q/E, pasang dengan Spasi. Simpan ke " + file + " dengan K.");
        while (true) {
            screen.drawMapMaker(view());
            Key key = screen.readKey();
            if (key.isClosed()) {
                return false;
            }
            if (key.is('p') || key.kind() == Key.Kind.ESCAPE) {
                return true;
            }
            handle(key);
        }
    }

    /** Proses satu tombol. Package-private supaya bisa dites tanpa layar. */
    void handle(Key key) {
        switch (key.kind()) {
            case ARROW_UP -> editor.moveCursor(Direction.UP);
            case ARROW_DOWN -> editor.moveCursor(Direction.DOWN);
            case ARROW_LEFT -> editor.moveCursor(Direction.LEFT);
            case ARROW_RIGHT -> editor.moveCursor(Direction.RIGHT);
            case ENTER -> paint();
            case CHARACTER -> handleCharacter(key.character());
            default -> { }
        }
    }

    private void handleCharacter(char c) {
        switch (c) {
            case 'w' -> editor.moveCursor(Direction.UP);
            case 's' -> editor.moveCursor(Direction.DOWN);
            case 'a' -> editor.moveCursor(Direction.LEFT);
            case 'd' -> editor.moveCursor(Direction.RIGHT);
            case 'q' -> {
                editor.previousBrush();
                info("Isi: " + editor.getBrush().label());
            }
            case 'e' -> {
                editor.nextBrush();
                info("Isi: " + editor.getBrush().label());
            }
            case ' ' -> paint();
            case 'x' -> {
                editor.erase();
                info("Tile dihapus menjadi lantai.");
            }
            case 'v' -> validate();
            case 'k' -> save();
            case 'l' -> loadCustom();
            case 'n' -> {
                editor.clear();
                info("Map kosong baru. Tambahkan P, 5 E, B, X, D, serta W/S/G.");
            }
            case 'r' -> loadDefault();
            default -> { }
        }
    }

    private void paint() {
        Brush brush = editor.getBrush();
        editor.paint();
        info(brush.label() + " dipasang" + (brush.isUnique() ? " (yang lama dipindah)." : "."));
    }

    private void validate() {
        ValidationReport report = editor.validate();
        if (report.isValid()) {
            status = "Map valid dan bisa diselesaikan. Simpan dengan K.";
            details = report.notes();
            error = false;
        } else {
            status = "Map belum valid (" + report.errorCount() + " kesalahan):";
            details = report.errors();
            error = true;
        }
    }

    private void save() {
        ValidationReport report = editor.validate();
        try {
            editor.save(file);
        } catch (IOException e) {
            LOG.warning("Gagal menyimpan map: " + e.getMessage());
            fail("Gagal menyimpan: " + e.getMessage(), List.of());
            return;
        }
        LOG.info(() -> "Map buatan disimpan ke " + file);
        if (report.isValid()) {
            status = "Tersimpan di " + file + ". Pilih map ini saat Start Game.";
            details = List.of();
            error = false;
        } else {
            fail("Tersimpan sebagai draft, tetapi belum bisa dimainkan:", report.errors());
        }
    }

    private void loadCustom() {
        if (!Files.exists(file)) {
            fail("Belum ada map buatan di " + file + ".", List.of());
            return;
        }
        try {
            editor.load(file);
            info("Map buatan dimuat dari " + file + ".");
        } catch (MapLoadException e) {
            fail(e.getMessage(), List.of());
        }
    }

    private void loadDefault() {
        try {
            editor.loadDefault();
            info("Map bawaan " + editor.getTheme().displayName() + " dimuat.");
        } catch (MapLoadException e) {
            fail(e.getMessage(), List.of());
        }
    }

    private void info(String message) {
        status = message;
        details = List.of();
        error = false;
    }

    private void fail(String message, List<String> more) {
        status = message;
        details = more;
        error = true;
    }

    MapMakerView view() {
        List<Brush> palette = editor.getPalette();
        return new MapMakerView(editor.rows(), editor.getCursor().x(), editor.getCursor().y(),
                palette.stream().map(Brush::symbol).toList(),
                palette.stream().map(Brush::label).toList(),
                editor.getBrushIndex(), status, details, error);
    }
}
