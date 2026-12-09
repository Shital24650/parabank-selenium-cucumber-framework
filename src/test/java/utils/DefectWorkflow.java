package utils;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import models.Defect;
import models.DefectPriority;
import models.DefectSeverity;
import models.DefectStatus;

/** Test-only defect lifecycle rules for synthetic QA exercises. */
public final class DefectWorkflow {
    private static final Map<DefectStatus, Set<DefectStatus>> ALLOWED = allowedTransitions();

    private DefectWorkflow() { }

    public static void triage(Defect defect, DefectSeverity severity, DefectPriority priority) {
        requireDefect(defect);
        Objects.requireNonNull(severity, "severity must not be null");
        Objects.requireNonNull(priority, "priority must not be null");
        requireStatus(defect, DefectStatus.NEW);
        defect.setTriage(severity, priority);
        defect.setStatus(DefectStatus.TRIAGED);
    }

    public static void transition(Defect defect, DefectStatus target) {
        requireDefect(defect);
        Objects.requireNonNull(target, "target status must not be null");
        if (target == DefectStatus.DUPLICATE || target == DefectStatus.REJECTED) {
            throw new IllegalArgumentException("use disposition() with a rationale or linked defect");
        }
        if (!ALLOWED.get(defect.status()).contains(target)) {
            throw new IllegalStateException(
                    "transition not allowed: " + defect.status() + " -> " + target);
        }
        if (target == DefectStatus.IN_PROGRESS || target == DefectStatus.FIXED
                || target == DefectStatus.READY_FOR_RETEST) {
            requireTriaged(defect);
        }
        defect.setStatus(target);
    }

    public static void disposition(Defect defect, DefectStatus disposition, String reference) {
        requireDefect(defect);
        if (disposition != DefectStatus.DUPLICATE && disposition != DefectStatus.REJECTED) {
            throw new IllegalArgumentException("disposition must be DUPLICATE or REJECTED");
        }
        if (defect.status() == DefectStatus.CLOSED || defect.status() == DefectStatus.DUPLICATE
                || defect.status() == DefectStatus.REJECTED) {
            throw new IllegalStateException("terminal defect cannot be dispositioned");
        }
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("disposition reference must not be blank");
        }
        defect.setDispositionReference(reference);
        defect.setStatus(disposition);
    }

    public static void recordRetest(Defect defect, boolean passed) {
        requireDefect(defect);
        requireStatus(defect, DefectStatus.READY_FOR_RETEST);
        defect.setStatus(passed ? DefectStatus.CLOSED : DefectStatus.REOPENED);
    }

    private static void requireDefect(Defect defect) {
        Objects.requireNonNull(defect, "defect must not be null");
    }

    private static void requireStatus(Defect defect, DefectStatus expected) {
        if (defect.status() != expected) {
            throw new IllegalStateException("expected status " + expected + " but was " + defect.status());
        }
    }

    private static void requireTriaged(Defect defect) {
        if (defect.severity() == null || defect.priority() == null) {
            throw new IllegalStateException("defect must be triaged before implementation work");
        }
    }

    private static Map<DefectStatus, Set<DefectStatus>> allowedTransitions() {
        Map<DefectStatus, Set<DefectStatus>> map = new EnumMap<>(DefectStatus.class);
        map.put(DefectStatus.NEW, EnumSet.of(DefectStatus.TRIAGED));
        map.put(DefectStatus.TRIAGED, EnumSet.of(DefectStatus.IN_PROGRESS));
        map.put(DefectStatus.IN_PROGRESS, EnumSet.of(DefectStatus.FIXED));
        map.put(DefectStatus.FIXED, EnumSet.of(DefectStatus.READY_FOR_RETEST));
        map.put(DefectStatus.READY_FOR_RETEST, EnumSet.noneOf(DefectStatus.class));
        map.put(DefectStatus.REOPENED, EnumSet.of(DefectStatus.IN_PROGRESS));
        map.put(DefectStatus.CLOSED, EnumSet.noneOf(DefectStatus.class));
        map.put(DefectStatus.REJECTED, EnumSet.noneOf(DefectStatus.class));
        map.put(DefectStatus.DUPLICATE, EnumSet.noneOf(DefectStatus.class));
        return Map.copyOf(map);
    }
}
