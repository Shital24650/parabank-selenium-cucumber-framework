package models;

import java.util.Objects;

/** Mutable workflow aggregate around an immutable defect report. */
public final class Defect {
    private final DefectReport report;
    private DefectStatus status = DefectStatus.NEW;
    private DefectSeverity severity;
    private DefectPriority priority;
    private String dispositionReference;

    public Defect(DefectReport report) {
        this.report = Objects.requireNonNull(report, "defect report must not be null");
    }

    public DefectReport report() { return report; }
    public DefectStatus status() { return status; }
    public DefectSeverity severity() { return severity; }
    public DefectPriority priority() { return priority; }
    public String dispositionReference() { return dispositionReference; }

    public void setStatus(DefectStatus status) { this.status = status; }
    public void setTriage(DefectSeverity severity, DefectPriority priority) {
        this.severity = severity;
        this.priority = priority;
    }
    public void setDispositionReference(String reference) { this.dispositionReference = reference; }
}
