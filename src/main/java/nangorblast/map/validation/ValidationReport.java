package nangorblast.map.validation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Hasil validasi: daftar kesalahan (membuat map tidak valid) dan catatan
 * informasi (misalnya perkiraan waktu penyelesaian).
 */
public final class ValidationReport {

    private final List<String> errors = new ArrayList<>();
    private final List<String> notes = new ArrayList<>();

    public void error(String message) {
        errors.add(message);
    }

    public void note(String message) {
        notes.add(message);
    }

    public boolean isValid() {
        return errors.isEmpty();
    }

    public int errorCount() {
        return errors.size();
    }

    public List<String> errors() {
        return Collections.unmodifiableList(errors);
    }

    public List<String> notes() {
        return Collections.unmodifiableList(notes);
    }

    /** Ringkasan multi-baris untuk ditampilkan ke pemain. */
    public String summary() {
        if (isValid()) {
            return "Map valid.";
        }
        StringBuilder sb = new StringBuilder("Map tidak valid (" + errors.size() + " kesalahan):");
        for (String e : errors) {
            sb.append(System.lineSeparator()).append("- ").append(e);
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return summary();
    }
}
