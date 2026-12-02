package nangorblast.map.validation;

import java.util.List;
import java.util.logging.Logger;

/**
 * Kumpulan aturan validasi yang dijalankan berurutan (Generics: bisa dipakai
 * untuk tipe apa pun, di sini dipakai untuk {@code MapBlueprint}).
 *
 * Jika aturan kritis menghasilkan kesalahan, aturan sesudahnya tidak
 * dijalankan.
 *
 * @param <T> tipe objek yang divalidasi
 */
public class RuleSet<T> {

    private static final Logger LOG = Logger.getLogger(RuleSet.class.getName());

    private final List<ValidationRule<? super T>> rules;

    public RuleSet(List<? extends ValidationRule<? super T>> rules) {
        this.rules = List.copyOf(rules);
    }

    public ValidationReport validate(T target) {
        ValidationReport report = new ValidationReport();
        for (ValidationRule<? super T> rule : rules) {
            int before = report.errorCount();
            rule.check(target, report);
            if (rule.isCritical() && report.errorCount() > before) {
                LOG.info(() -> "Validasi berhenti di aturan kritis '" + rule.name() + "'");
                break;
            }
        }
        return report;
    }

    public List<ValidationRule<? super T>> rules() {
        return rules;
    }
}
