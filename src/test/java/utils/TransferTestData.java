package utils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import models.TransferRecord;
import models.TransferStatus;

/** Small, deterministic Java 17 utilities for synthetic transfer test data. */
public final class TransferTestData {
    private TransferTestData() { }

    public static List<TransferRecord> completed(List<TransferRecord> transfers) {
        return safeCopy(transfers).stream()
                .filter(transfer -> transfer.status() == TransferStatus.COMPLETED)
                .toList();
    }

    public static Optional<TransferRecord> findByReference(
            List<TransferRecord> transfers, String reference) {
        if (reference == null || reference.isBlank()) {
            return Optional.empty();
        }
        return safeCopy(transfers).stream()
                .filter(transfer -> transfer.reference().equals(reference))
                .findFirst();
    }

    public static Map<String, BigDecimal> totalsByCurrency(List<TransferRecord> transfers) {
        Map<String, BigDecimal> totals = safeCopy(transfers).stream()
                .collect(Collectors.groupingBy(
                        TransferRecord::currency,
                        TreeMap::new,
                        Collectors.mapping(
                                TransferRecord::amount,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
        return Collections.unmodifiableMap(totals);
    }

    public static Set<String> duplicateReferences(List<TransferRecord> transfers) {
        Map<String, Long> counts = safeCopy(transfers).stream()
                .collect(Collectors.groupingBy(
                        TransferRecord::reference, Collectors.counting()));
        Set<String> duplicates = counts.entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey)
                .collect(Collectors.toCollection(TreeSet::new));
        return Collections.unmodifiableSet(duplicates);
    }

    private static List<TransferRecord> safeCopy(List<TransferRecord> transfers) {
        if (transfers == null) {
            return List.of();
        }
        return List.copyOf(new ArrayList<>(transfers));
    }
}
