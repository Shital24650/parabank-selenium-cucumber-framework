package unit;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;

import java.math.BigDecimal;
import models.AccountStatus;
import models.BankAccount;
import models.TransferResult;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.BankingOperations;

/** Browser-free tests for synthetic account and transaction business rules. */
public class BankingOperationsTest {
    private BankAccount account(String number, String balance) {
        return new BankAccount(number, "INR", new BigDecimal(balance), AccountStatus.ACTIVE);
    }

    @Test
    public void depositIncreasesBalanceWithoutMutatingOriginalAccount() {
        BankAccount original = account("A-100", "100.00");
        BankAccount updated = BankingOperations.deposit(original, new BigDecimal("25.50"));
        assertEquals(updated.balance(), new BigDecimal("125.50"));
        assertEquals(original.balance(), new BigDecimal("100.00"));
    }

    @Test
    public void withdrawalReducesBalanceAndAllowsExactFullWithdrawal() {
        BankAccount updated = BankingOperations.withdraw(account("A-100", "100.00"),
                new BigDecimal("100.00"));
        assertEquals(updated.balance(), new BigDecimal("0.00"));
    }

    @Test
    public void transferDebitsAndCreditsBothAccountsExactly() {
        BankAccount source = account("A-100", "150.00");
        BankAccount destination = account("A-200", "20.00");
        TransferResult result = BankingOperations.transfer(source, destination,
                new BigDecimal("49.75"));
        assertEquals(result.source().balance(), new BigDecimal("100.25"));
        assertEquals(result.destination().balance(), new BigDecimal("69.75"));
        assertEquals(source.balance(), new BigDecimal("150.00"));
        assertEquals(destination.balance(), new BigDecimal("20.00"));
    }

    @Test
    public void transferPreservesCombinedBalance() {
        BankAccount source = account("A-100", "150.00");
        BankAccount destination = account("A-200", "20.00");
        TransferResult result = BankingOperations.transfer(source, destination,
                new BigDecimal("49.75"));
        assertEquals(result.source().balance().add(result.destination().balance()),
                source.balance().add(destination.balance()));
    }

    @DataProvider(name = "invalidAmounts")
    public Object[][] invalidAmounts() {
        return new Object[][] {
            { "0.00" }, { "-0.01" }, { "1.001" }
        };
    }

    @Test(dataProvider = "invalidAmounts")
    public void depositRejectsZeroNegativeAndExcessPrecision(String amount) {
        assertThrows(IllegalArgumentException.class,
                () -> BankingOperations.deposit(account("A-100", "10.00"),
                        new BigDecimal(amount)));
    }

    @Test
    public void withdrawalRejectsInsufficientFunds() {
        assertThrows(IllegalStateException.class,
                () -> BankingOperations.withdraw(account("A-100", "10.00"),
                        new BigDecimal("10.01")));
    }

    @Test
    public void transferRejectsInsufficientFundsWithoutChangingInputs() {
        BankAccount source = account("A-100", "10.00");
        BankAccount destination = account("A-200", "5.00");
        assertThrows(IllegalStateException.class,
                () -> BankingOperations.transfer(source, destination, new BigDecimal("10.01")));
        assertEquals(source.balance(), new BigDecimal("10.00"));
        assertEquals(destination.balance(), new BigDecimal("5.00"));
    }

    @Test
    public void transferRejectsCurrencyMismatchAndSameAccount() {
        BankAccount inr = account("A-100", "100.00");
        BankAccount usd = new BankAccount("A-200", "USD", new BigDecimal("10.00"),
                AccountStatus.ACTIVE);
        assertThrows(IllegalArgumentException.class,
                () -> BankingOperations.transfer(inr, usd, new BigDecimal("1.00")));
        assertThrows(IllegalArgumentException.class,
                () -> BankingOperations.transfer(inr, inr, new BigDecimal("1.00")));
    }

    @Test
    public void frozenAndClosedAccountsCannotTransact() {
        BankAccount frozen = new BankAccount("A-300", "INR", new BigDecimal("10.00"),
                AccountStatus.FROZEN);
        BankAccount closed = new BankAccount("A-400", "INR", new BigDecimal("10.00"),
                AccountStatus.CLOSED);
        assertThrows(IllegalStateException.class,
                () -> BankingOperations.deposit(frozen, new BigDecimal("1.00")));
        assertThrows(IllegalStateException.class,
                () -> BankingOperations.withdraw(closed, new BigDecimal("1.00")));
    }

    @Test
    public void accountRejectsNegativeBalanceAndInvalidCurrency() {
        assertThrows(IllegalArgumentException.class,
                () -> new BankAccount("A-500", "INR", new BigDecimal("-0.01"),
                        AccountStatus.ACTIVE));
        assertThrows(IllegalArgumentException.class,
                () -> new BankAccount("A-500", "inr", new BigDecimal("1.00"),
                        AccountStatus.ACTIVE));
    }
}
