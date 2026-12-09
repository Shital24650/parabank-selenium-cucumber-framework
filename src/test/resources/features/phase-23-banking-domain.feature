@phase23 @unit @banking
Feature: Banking account and transaction business rules

  Scenario: Deposit and withdrawal update an account balance
    Given an active INR account "AC-100" with balance "100.00"
    When I deposit "25.50" and then withdraw "10.25"
    Then the account balance should be "115.25"

  Scenario: A transfer debits the source and credits the destination
    Given an active INR account "AC-200" with balance "150.00"
    And an active INR account "AC-300" with balance "20.00"
    When I transfer "49.75" from "AC-200" to "AC-300"
    Then account "AC-200" should have balance "100.25"
    And account "AC-300" should have balance "69.75"

  Scenario: A withdrawal cannot overdraw an account
    Given an active INR account "AC-400" with balance "10.00"
    When I attempt to withdraw "10.01"
    Then the banking operation should be rejected with "insufficient funds"

  Scenario: Frozen accounts cannot receive deposits
    Given a frozen INR account "AC-500" with balance "10.00"
    When I attempt to deposit "1.00"
    Then the banking operation should be rejected with "account must be active"
