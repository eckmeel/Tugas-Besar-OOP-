package nangorblast.map;

import java.nio.file.Path;

import nangorblast.map.exception.MapLoadException;
import nangorblast.map.render.MapRenderer;
import nangorblast.map.validation.MapValidator;
import nangorblast.map.validation.ValidationReport;

/**
 * Alat bantu baris perintah untuk memeriksa file map tanpa menjalankan game:
 * menampilkan layout dan hasil validasi F00.3.
 *
 * <pre>
 *   make map-check                                   (map Blue Resort bawaan)
 *   make map-check MAP=config/maps/invalid/xxx.txt   (file lain)
 * </pre>
 * Exit code 0 jika valid, 1 jika tidak valid, 2 jika file gagal dibaca.
 */
public final class MapCheck {

    private MapCheck() { }

    public static void main(String[] args) {
        MapTheme theme = MapTheme.BLUE_RESORT;
        Path file = args.length > 0 ? Path.of(args[0]) : theme.layoutPath();
        MapBlueprint blueprint;
        try {
            blueprint = MapLoader.read(file, theme);
        } catch (MapLoadException e) {
            System.out.println(e.getMessage());
            System.exit(2);
            return;
        }
        System.out.println("File : " + file);
        System.out.println("Tipe : " + theme.displayName());
        System.out.println();
        System.out.print(new MapRenderer().toGridText(blueprint.layoutLines()));
        System.out.println();
        ValidationReport report = MapValidator.validate(blueprint);
        System.out.println(report.summary());
        report.notes().forEach(n -> System.out.println("  " + n));
        System.exit(report.isValid() ? 0 : 1);
    }
}
