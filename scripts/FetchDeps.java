import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Unduh library yang dibutuhkan (Lanterna) dari Maven Central ke folder lib/,
 * lalu cocokkan checksum SHA-1-nya. Dipanggil otomatis oleh `make`.
 *
 * Ditulis dalam Java supaya jalan di Windows, Linux, dan macOS tanpa curl/wget.
 *
 * Pemakaian: java scripts/FetchDeps.java lib [base-url]
 */
public class FetchDeps {

    private static final String DEFAULT_BASE = "https://repo1.maven.org/maven2";
    private static final String[][] DEPS = {
        {"com/googlecode/lanterna/lanterna/3.1.3", "lanterna-3.1.3.jar"},
    };

    public static void main(String[] args) throws Exception {
        Path libDir = Path.of(args.length > 0 ? args[0] : "lib");
        String base = args.length > 1 ? args[1] : DEFAULT_BASE;
        Files.createDirectories(libDir);
        HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();

        for (String[] dep : DEPS) {
            Path target = libDir.resolve(dep[1]);
            if (Files.exists(target)) {
                continue;
            }
            String url = base + "/" + dep[0] + "/" + dep[1];
            System.out.println("Mengunduh " + url);
            byte[] jar = get(http, url);
            String expected = new String(get(http, url + ".sha1")).trim().split("\\s+")[0];
            String actual = sha1(jar);
            if (!actual.equalsIgnoreCase(expected)) {
                throw new IOException("Checksum " + dep[1] + " tidak cocok: " + actual + " != " + expected);
            }
            Path tmp = Files.createTempFile(libDir, dep[1], ".part");
            Files.write(tmp, jar);
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Tersimpan di " + target);
        }
    }

    private static byte[] get(HttpClient http, String url) throws IOException, InterruptedException {
        HttpResponse<byte[]> res = http.send(HttpRequest.newBuilder(URI.create(url)).build(),
                HttpResponse.BodyHandlers.ofByteArray());
        if (res.statusCode() != 200) {
            throw new IOException("Gagal mengunduh " + url + " (HTTP " + res.statusCode() + ")");
        }
        return res.body();
    }

    private static String sha1(byte[] data) throws NoSuchAlgorithmException {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(data));
    }
}
