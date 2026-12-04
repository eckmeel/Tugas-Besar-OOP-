package nangorblast.score;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.logging.Logger;

public class HighScoreTable {

    public static final Path DEFAULT_FILE = Path.of("highscores.properties");

    private static final Logger LOG = Logger.getLogger(HighScoreTable.class.getName());

    private final Path file;
    private final Properties scores = new Properties();

    public HighScoreTable(Path file) {
        this.file = file;
        if (Files.exists(file)) {
            try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                scores.load(in);
            } catch (IOException | IllegalArgumentException e) {
                LOG.warning("High score tidak bisa dibaca: " + e.getMessage());
            }
        }
    }

    public synchronized int best(String key) {
        try {
            return Integer.parseInt(scores.getProperty(key, "0").trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public synchronized boolean submit(String key, int score) {
        if (score <= 0 || score <= best(key)) {
            return false;
        }
        scores.setProperty(key, String.valueOf(score));
        try (Writer out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            scores.store(out, "Nangor Blast high score");
        } catch (IOException e) {
            LOG.warning("High score tidak bisa disimpan: " + e.getMessage());
        }
        return true;
    }
}
