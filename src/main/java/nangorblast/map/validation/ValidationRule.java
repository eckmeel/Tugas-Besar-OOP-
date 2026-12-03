package nangorblast.map.validation;

public interface ValidationRule<T> {
    String name();
    void check(T target, ValidationReport report);

    default boolean isCritical() {
        return false;
    }
}
