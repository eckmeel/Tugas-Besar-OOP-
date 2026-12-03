package nangorblast.map.exception;

import java.util.List;

import nangorblast.map.validation.ValidationReport;

public class InvalidMapException extends MapException {

    private static final long serialVersionUID = 1L;

    private final transient ValidationReport report;

    public InvalidMapException(ValidationReport report) {
        super(report.summary());
        this.report = report;
    }

    public List<String> getErrors() {
        return report.errors();
    }

    public ValidationReport getReport() {
        return report;
    }
}
