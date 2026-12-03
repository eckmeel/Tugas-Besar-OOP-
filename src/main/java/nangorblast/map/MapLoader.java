package nangorblast.map;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import nangorblast.map.exception.MapException;
import nangorblast.map.exception.MapLoadException;
import nangorblast.map.validation.MapValidator;


public final class MapLoader {

    public static final char COMMENT_PREFIX = ';';

    private static final Logger LOG = Logger.getLogger(MapLoader.class.getName());

    private MapLoader() { }

    public static GameMap load(MapTheme theme) throws MapException {
        return load(theme.layoutPath(), theme);
    }

    public static GameMap load(Path file, MapTheme theme) throws MapException {
        MapBlueprint blueprint = read(file, theme);
        MapValidator.validateOrThrow(blueprint);
        GameMap map = new GameMap(blueprint);
        LOG.info(() -> "Map " + theme.displayName() + " dimuat dari " + file);
        return map;
    }

    public static MapBlueprint read(Path file, MapTheme theme) throws MapLoadException {
        try {
            return parse(Files.readAllLines(file, StandardCharsets.UTF_8), theme);
        } catch (NoSuchFileException e) {
            throw new MapLoadException("File map tidak ditemukan: " + file.toAbsolutePath()
                    + ". Jalankan program dari folder root repository.", e);
        } catch (IOException e) {
            throw new MapLoadException("Gagal membaca file map " + file + ": " + e.getMessage(), e);
        }
    }

    public static MapBlueprint parse(List<String> lines, MapTheme theme) {
        List<String> rows = new ArrayList<>();
        for (String line : lines) {
            String row = line.stripTrailing();
            if (row.isEmpty() || row.charAt(0) == COMMENT_PREFIX) {
                continue;
            }
            rows.add(row);
        }
        return MapBlueprint.fromLayout(rows, theme);
    }
}
