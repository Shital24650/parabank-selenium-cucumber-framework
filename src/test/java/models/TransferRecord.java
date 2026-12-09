package models;

import java.math.BigDecimal;
import java.util.Objects;

/** Immutable synthetic transfer data used by Java fundamentals tests. */
public record TransferRecord(
        String reference,
        String currency,
        BigDecimal amount,
        TransferStatus status) {

    public TransferRecord {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("reference must not be blank");
        }
        if (currency == null || !currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("currency must be a three-letter uppercase code");
        }
        Objects.requireNonNull(amount, "amount must not be null");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }
        Objects.requireNonNull(status, "status must not be null");
    }
}
