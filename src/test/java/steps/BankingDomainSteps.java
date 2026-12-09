package steps;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import models.AccountStatus;
import models.BankAccount;
import models.TransferResult;
import utils.BankingOperations;

/** Scenario-scoped Gherkin steps for synthetic banking business rules. */
public class BankingDomainSteps {
    private final Map<String, BankAccount> accounts = new HashMap<>();
    private RuntimeException failure;

    @Given("an active INR account {string} with balance {string}")
    public void activeAccount(String number, String balance) {
        accounts.put(number, new BankAccount(number, "INR", new BigDecimal(balance),
                AccountStatus.ACTIVE));
    }

    @Given("a frozen INR account {string} with balance {string}")
    public void frozenAccount(String number, String balance) {
        accounts.put(number, new BankAccount(number, "INR", new BigDecimal(balance),
                AccountStatus.FROZEN));
    }

    @When("I deposit {string} and then withdraw {string}")
    public void depositThenWithdraw(String deposit, String withdrawal) {
        BankAccount account = accounts.values().iterator().next();
        BankAccount afterDeposit = BankingOperations.deposit(account, new BigDecimal(deposit));
        BankAccount afterWithdrawal = BankingOperations.withdraw(afterDeposit,
                new BigDecimal(withdrawal));
        accounts.put(account.accountNumber(), afterWithdrawal);
    }

    @When("I transfer {string} from {string} to {string}")
    public void transfer(String amount, String sourceNumber, String destinationNumber) {
        TransferResult result = BankingOperations.transfer(accounts.get(sourceNumber),
                accounts.get(destinationNumber), new BigDecimal(amount));
        accounts.put(sourceNumber, result.source());
        accounts.put(destinationNumber, result.destination());
    }

    @When("I attempt to withdraw {string}")
    public void attemptWithdrawal(String amount) {
        attempt(() -> BankingOperations.withdraw(accounts.values().iterator().next(),
                new BigDecimal(amount)));
    }

    @When("I attempt to deposit {string}")
    public void attemptDeposit(String amount) {
        attempt(() -> BankingOperations.deposit(accounts.values().iterator().next(),
                new BigDecimal(amount)));
    }

    @Then("the account balance should be {string}")
    public void accountBalanceShouldBe(String expected) {
        assertEquals(accounts.values().iterator().next().balance(), new BigDecimal(expected));
    }

    @Then("account {string} should have balance {string}")
    public void namedAccountBalanceShouldBe(String number, String expected) {
        assertEquals(accounts.get(number).balance(), new BigDecimal(expected));
    }

    @Then("the banking operation should be rejected with {string}")
    public void operationShouldBeRejected(String message) {
        assertTrue(failure instanceof RuntimeException, "Expected a banking rule failure");
        assertEquals(failure.getMessage(), message);
    }

    private void attempt(Runnable operation) {
        failure = null;
        try {
            operation.run();
        } catch (RuntimeException exception) {
            failure = exception;
        }
    }
}
