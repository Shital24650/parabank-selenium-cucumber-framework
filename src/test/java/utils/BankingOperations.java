package utils;

import java.math.BigDecimal;
import java.util.Objects;
import models.AccountStatus;
import models.BankAccount;
import models.TransferResult;

/** Test-only business rules for synthetic banking-domain scenarios. */
public final class BankingOperations {
    private BankingOperations() { }

    public static BankAccount deposit(BankAccount account, BigDecimal amount) {
        requireActive(account);
        requirePositiveMoney(amount);
        return withBalance(account, account.balance().add(amount));
    }

    public static BankAccount withdraw(BankAccount account, BigDecimal amount) {
        requireActive(account);
        requirePositiveMoney(amount);
        if (account.balance().compareTo(amount) < 0) {
            throw new IllegalStateException("insufficient funds");
        }
        return withBalance(account, account.balance().subtract(amount));
    }

    public static TransferResult transfer(
            BankAccount source, BankAccount destination, BigDecimal amount) {
        requireActive(source);
        requireActive(destination);
        requirePositiveMoney(amount);
        if (!source.currency().equals(destination.currency())) {
            throw new IllegalArgumentException("currency mismatch");
        }
        if (source.accountNumber().equals(destination.accountNumber())) {
            throw new IllegalArgumentException("source and destination accounts must differ");
        }
        if (source.balance().compareTo(amount) < 0) {
            throw new IllegalStateException("insufficient funds");
        }
        // Validate every rule before constructing either result account.
        BankAccount updatedSource = withBalance(source, source.balance().subtract(amount));
        BankAccount updatedDestination = withBalance(
                destination, destination.balance().add(amount));
        return new TransferResult(updatedSource, updatedDestination);
    }

    private static void requireActive(BankAccount account) {
        Objects.requireNonNull(account, "account must not be null");
        if (account.status() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("account must be active");
        }
    }

    private static void requirePositiveMoney(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount must not be null");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("amount must not have more than two decimal places");
        }
    }

    private static BankAccount withBalance(BankAccount account, BigDecimal balance) {
        return new BankAccount(account.accountNumber(), account.currency(), balance, account.status());
    }
}
