package unit;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import models.TransferRecord;
import models.TransferStatus;
import org.testng.annotations.Test;
import utils.TransferTestData;

/** Browser-free tests for Java 17 language and collections fundamentals. */
public class TransferTestDataTest {

    private TransferRecord transfer(
            String reference, String currency, String amount, TransferStatus status) {
        return new TransferRecord(reference, currency, new BigDecimal(amount), status);
    }

    private List<TransferRecord> sampleTransfers() {
        return List.of(
                transfer("TX-100", "INR", "100.10", TransferStatus.COMPLETED),
                transfer("TX-101", "INR", "25.25", TransferStatus.PENDING),
                transfer("TX-102", "USD", "10.00", TransferStatus.COMPLETED),
                transfer("TX-100", "INR", "5.00", TransferStatus.REJECTED));
    }

    @Test
    public void recordValidatesRequiredFields() {
        assertThrows(IllegalArgumentException.class,
                () -> transfer(" ", "INR", "10.00", TransferStatus.PENDING));
        assertThrows(IllegalArgumentException.class,
                () -> transfer("TX-1", "inr", "10.00", TransferStatus.PENDING));
        assertThrows(IllegalArgumentException.class,
                () -> transfer("TX-1", "INR", "0.00", TransferStatus.PENDING));
        assertThrows(IllegalArgumentException.class,
                () -> transfer("TX-1", "INR", "-1.00", TransferStatus.PENDING));
        assertThrows(NullPointerException.class,
                () -> new TransferRecord("TX-1", "INR", null, TransferStatus.PENDING));
    }

    @Test
    public void recordUsesValueBasedEquality() {
        TransferRecord first = transfer("TX-1", "INR", "10.00", TransferStatus.COMPLETED);
        TransferRecord second = transfer("TX-1", "INR", "10.00", TransferStatus.COMPLETED);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void completedReturnsOnlyCompletedTransfers() {
        List<TransferRecord> result = TransferTestData.completed(sampleTransfers());
        assertEquals(result.size(), 2);
        assertTrue(result.stream().allMatch(t -> t.status() == TransferStatus.COMPLETED));
    }

    @Test
    public void lookupUsesOptionalForMissingAndFoundReferences() {
        assertTrue(TransferTestData.findByReference(sampleTransfers(), "TX-100").isPresent());
        assertEquals(
                TransferTestData.findByReference(sampleTransfers(), "UNKNOWN"),
                Optional.empty());
        assertEquals(TransferTestData.findByReference(sampleTransfers(), " "), Optional.empty());
    }

    @Test
    public void totalsUseBigDecimalAndGroupByCurrency() {
        Map<String, BigDecimal> totals =
                TransferTestData.totalsByCurrency(sampleTransfers());
        assertEquals(totals.get("INR"), new BigDecimal("130.35"));
        assertEquals(totals.get("USD"), new BigDecimal("10.00"));
    }

    @Test
    public void duplicateReferencesAreSortedAndUnique() {
        assertEquals(
                TransferTestData.duplicateReferences(sampleTransfers()),
                Set.of("TX-100"));
    }

    @Test
    public void resultsAreImmutable() {
        assertThrows(UnsupportedOperationException.class,
                () -> TransferTestData.completed(sampleTransfers()).add(
                        transfer("TX-200", "INR", "1.00", TransferStatus.COMPLETED)));
        assertThrows(UnsupportedOperationException.class,
                () -> TransferTestData.totalsByCurrency(sampleTransfers()).put(
                        "EUR", new BigDecimal("1.00")));
        assertThrows(UnsupportedOperationException.class,
                () -> TransferTestData.duplicateReferences(sampleTransfers()).add("TX-999"));
    }

    @Test
    public void nullInputProducesSafeEmptyResults() {
        assertEquals(TransferTestData.completed(null), List.of());
        assertEquals(TransferTestData.findByReference(null, "TX-1"), Optional.empty());
        assertEquals(TransferTestData.totalsByCurrency(null), Map.of());
        assertEquals(TransferTestData.duplicateReferences(null), Set.of());
    }

    @Test
    public void inputListChangesCannotMutatePreviouslyReturnedResults() {
        List<TransferRecord> source = new ArrayList<>(sampleTransfers());
        List<TransferRecord> result = TransferTestData.completed(source);
        source.clear();
        assertEquals(result.size(), 2);
        assertFalse(result.isEmpty());
    }
}
