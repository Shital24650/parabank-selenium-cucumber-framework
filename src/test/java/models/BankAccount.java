package models;

import java.math.BigDecimal;
import java.util.Objects;

/** Immutable synthetic account used only by banking-domain tests. */
public record BankAccount(String accountNumber, String currency, BigDecimal balance, AccountStatus status) {
    public BankAccount {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("account number must not be blank");
        }
        if (currency == null || !currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("currency must be a three-letter uppercase code");
        }
        Objects.requireNonNull(balance, "balance must not be null");
        if (balance.signum() < 0) {
            throw new IllegalArgumentException("balance must not be negative");
        }
        if (balance.scale() > 2) {
            throw new IllegalArgumentException("balance must not have more than two decimal places");
        }
        Objects.requireNonNull(status, "status must not be null");
    }
}
