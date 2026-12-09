package steps;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import models.TransferRecord;
import models.TransferStatus;
import utils.TransferTestData;

/** Scenario-scoped BDD steps for deterministic synthetic transfer examples. */
public class TransferBddSteps {

    private List<TransferRecord> transfers = List.of();
    private Map<String, BigDecimal> currencyTotals = Map.of();
    private Set<String> duplicateReferences = Set.of();
    private RuntimeException creationFailure;

    @Given("the following synthetic transfer records:")
    public void givenTransferRecords(DataTable table) {
        transfers = table.asMaps(String.class, String.class).stream()
                .map(row -> new TransferRecord(
                        row.get("reference"),
                        row.get("currency"),
                        new BigDecimal(row.get("amount")),
                        TransferStatus.valueOf(row.get("status"))))
                .toList();
    }

    @When("I calculate the totals and duplicate references")
    public void calculateTotalsAndDuplicates() {
        currencyTotals = TransferTestData.totalsByCurrency(transfers);
        duplicateReferences = TransferTestData.duplicateReferences(transfers);
    }

    @Then("currency totals should be:")
    public void currencyTotalsShouldBe(DataTable table) {
        Map<String, BigDecimal> expected = new TreeMap<>();
        for (Map<String, String> row : table.asMaps(String.class, String.class)) {
            expected.put(row.get("currency"), new BigDecimal(row.get("total")));
        }
        assertEquals(currencyTotals, expected, "Currency totals did not match the Gherkin table");
    }

    @Then("duplicate references should be:")
    public void duplicateReferencesShouldBe(DataTable table) {
        List<String> expected = table.asMaps(String.class, String.class).stream()
                .map(row -> row.get("reference"))
                .toList();
        assertEquals(new ArrayList<>(duplicateReferences), expected,
                "Duplicate references did not match the Gherkin table");
    }

    @Given("I attempt to create a transfer with reference {string} currency {string} amount {string}")
    public void attemptToCreateTransfer(String reference, String currency, String amount) {
        creationFailure = null;
        try {
            new TransferRecord(
                    reference, currency, new BigDecimal(amount), TransferStatus.PENDING);
        } catch (RuntimeException exception) {
            creationFailure = exception;
        }
    }

    @Then("the transfer should be rejected with an illegal argument")
    public void transferShouldBeRejected() {
        assertTrue(creationFailure instanceof IllegalArgumentException,
                "Expected IllegalArgumentException but got "
                        + (creationFailure == null ? "no exception"
                                : creationFailure.getClass().getSimpleName()));
    }
}
