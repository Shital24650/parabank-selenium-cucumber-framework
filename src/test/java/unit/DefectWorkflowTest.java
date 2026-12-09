package unit;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;

import java.util.List;
import models.Defect;
import models.DefectPriority;
import models.DefectReport;
import models.DefectSeverity;
import models.DefectStatus;
import org.testng.annotations.Test;
import utils.DefectWorkflow;

/** Browser-free tests for defect quality, triage, lifecycle, and retesting. */
public class DefectWorkflowTest {
    private DefectReport report() {
        return new DefectReport("BUG-101", "Synthetic transfer confirmation shows stale balance",
                List.of("Sign in as synthetic user", "Submit a same-currency transfer",
                        "Open transaction history"),
                "Displayed balance reflects the completed transfer",
                "Displayed balance remains unchanged until page refresh",
                "QA | Chrome latest | test environment", "artifact://synthetic/BUG-101");
    }

    private Defect triagedDefect() {
        Defect defect = new Defect(report());
        DefectWorkflow.triage(defect, DefectSeverity.HIGH, DefectPriority.P2);
        return defect;
    }

    @Test
    public void reportRequiresReproducibleDetailsAndEvidence() {
        assertThrows(IllegalArgumentException.class, () -> new DefectReport("BUG-1", " ",
                List.of("step"), "expected", "actual", "QA", "evidence"));
        assertThrows(IllegalArgumentException.class, () -> new DefectReport("BUG-1", "Title",
                List.of(), "expected", "actual", "QA", "evidence"));
        assertThrows(IllegalArgumentException.class, () -> new DefectReport("BUG-1", "Title",
                List.of("step"), "expected", "actual", "QA", " "));
    }

    @Test
    public void reportCopiesReproductionStepsDefensively() {
        java.util.ArrayList<String> steps = new java.util.ArrayList<>(List.of("step one"));
        DefectReport report = new DefectReport("BUG-2", "Title", steps,
                "expected", "actual", "QA", "evidence");
        steps.add("mutated");
        assertEquals(report.reproductionSteps().size(), 1);
        assertThrows(UnsupportedOperationException.class,
                () -> report.reproductionSteps().add("another"));
    }

    @Test
    public void severityAndPriorityAreIndependentTriageFields() {
        Defect defect = new Defect(report());
        DefectWorkflow.triage(defect, DefectSeverity.CRITICAL, DefectPriority.P3);
        assertEquals(defect.severity(), DefectSeverity.CRITICAL);
        assertEquals(defect.priority(), DefectPriority.P3);
        assertEquals(defect.status(), DefectStatus.TRIAGED);
    }

    @Test
    public void completeLifecycleClosesOnlyAfterSuccessfulRetest() {
        Defect defect = triagedDefect();
        DefectWorkflow.transition(defect, DefectStatus.IN_PROGRESS);
        DefectWorkflow.transition(defect, DefectStatus.FIXED);
        DefectWorkflow.transition(defect, DefectStatus.READY_FOR_RETEST);
        DefectWorkflow.recordRetest(defect, true);
        assertEquals(defect.status(), DefectStatus.CLOSED);
    }

    @Test
    public void failedRetestReopensDefectForFurtherWork() {
        Defect defect = triagedDefect();
        DefectWorkflow.transition(defect, DefectStatus.IN_PROGRESS);
        DefectWorkflow.transition(defect, DefectStatus.FIXED);
        DefectWorkflow.transition(defect, DefectStatus.READY_FOR_RETEST);
        DefectWorkflow.recordRetest(defect, false);
        assertEquals(defect.status(), DefectStatus.REOPENED);
        DefectWorkflow.transition(defect, DefectStatus.IN_PROGRESS);
        assertEquals(defect.status(), DefectStatus.IN_PROGRESS);
    }

    @Test
    public void cannotStartImplementationBeforeTriage() {
        Defect defect = new Defect(report());
        assertThrows(IllegalStateException.class,
                () -> DefectWorkflow.transition(defect, DefectStatus.IN_PROGRESS));
    }

    @Test
    public void cannotSkipLifecycleOrCloseWithoutRetest() {
        Defect defect = triagedDefect();
        assertThrows(IllegalStateException.class,
                () -> DefectWorkflow.transition(defect, DefectStatus.CLOSED));
        assertThrows(IllegalStateException.class,
                () -> DefectWorkflow.recordRetest(defect, true));
    }

    @Test
    public void duplicateAndRejectedDispositionsRequireReferences() {
        Defect duplicate = new Defect(report());
        assertThrows(IllegalArgumentException.class,
                () -> DefectWorkflow.disposition(duplicate, DefectStatus.DUPLICATE, " "));
        DefectWorkflow.disposition(duplicate, DefectStatus.DUPLICATE, "BUG-099");
        assertEquals(duplicate.status(), DefectStatus.DUPLICATE);
        assertEquals(duplicate.dispositionReference(), "BUG-099");

        Defect rejected = new Defect(report());
        DefectWorkflow.disposition(rejected, DefectStatus.REJECTED, "Not reproducible after review");
        assertEquals(rejected.status(), DefectStatus.REJECTED);
    }

    @Test
    public void terminalDefectsCannotBeChanged() {
        Defect defect = new Defect(report());
        DefectWorkflow.disposition(defect, DefectStatus.REJECTED, "Out of scope for exercise");
        assertThrows(IllegalStateException.class,
                () -> DefectWorkflow.disposition(defect, DefectStatus.DUPLICATE, "BUG-100"));
    }
}
