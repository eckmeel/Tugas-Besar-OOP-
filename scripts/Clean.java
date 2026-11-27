import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Hapus folder secara rekursif. Dipakai `make clean` supaya jalan di
 * PowerShell/cmd maupun Git Bash (tanpa `rm -rf`).
 *
 * Pemakaian: java scripts/Clean.java build
 */
public class Clean {
    public static void main(String[] args) throws IOException {
        for (String arg : args) {
            Path dir = Path.of(arg);
            if (!Files.exists(dir)) {
                continue;
            }
            try (Stream<Path> paths = Files.walk(dir)) {
                for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(p);
                }
            }
        }
    }
}
