package nangorblast.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Logging terstruktur ke file {@code logs/nangorblast.log}.
 *
 * Log tidak ditulis ke terminal karena terminal dipakai untuk menggambar
 * permainan. Setiap baris mencantumkan nama thread (main, input, game-loop,
 * enemy-loop, ...) supaya mudah melacak masalah concurrency.
 */
public final class GameLog {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private GameLog() { }

    public static void init() {
        Logger root = Logger.getLogger("");
        for (Handler h : root.getHandlers()) {
            root.removeHandler(h);
        }
        try {
            Path dir = Path.of("logs");
            Files.createDirectories(dir);
            FileHandler file = new FileHandler(dir.resolve("nangorblast.log").toString(), false);
            file.setEncoding("UTF-8");
            file.setFormatter(new ThreadFormatter());
            root.addHandler(file);
            root.setLevel(Level.INFO);
        } catch (IOException e) {
            // Tanpa file log permainan tetap bisa jalan.
            root.setLevel(Level.OFF);
        }
    }

    private static final class ThreadFormatter extends Formatter {
        @Override
        public String format(LogRecord r) {
            String line = String.format("[%s] [%s] %-7s %s - %s%n",
                    LocalTime.now().format(TIME),
                    Thread.currentThread().getName(),
                    r.getLevel(),
                    shortName(r.getLoggerName()),
                    formatMessage(r));
            if (r.getThrown() != null) {
                StringBuilder sb = new StringBuilder(line);
                sb.append("    ").append(r.getThrown()).append(System.lineSeparator());
                for (StackTraceElement el : r.getThrown().getStackTrace()) {
                    sb.append("        at ").append(el).append(System.lineSeparator());
                }
                return sb.toString();
            }
            return line;
        }

        private static String shortName(String name) {
            if (name == null) {
                return "";
            }
            int i = name.lastIndexOf('.');
            return i < 0 ? name : name.substring(i + 1);
        }
    }
}
