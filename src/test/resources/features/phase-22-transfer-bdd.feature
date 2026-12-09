@phase22 @unit @bdd
Feature: Transfer validation and reconciliation examples

  Scenario: Calculate currency totals and identify duplicate references from a data table
    Given the following synthetic transfer records:
      | reference | currency | amount | status    |
      | TX-100    | INR      | 100.10 | COMPLETED |
      | TX-101    | INR      | 25.25  | PENDING   |
      | TX-102    | USD      | 10.00  | COMPLETED |
      | TX-100    | INR      | 5.00   | REJECTED  |
    When I calculate the totals and duplicate references
    Then currency totals should be:
      | currency | total  |
      | INR      | 130.35 |
      | USD      | 10.00  |
    And duplicate references should be:
      | reference |
      | TX-100    |

  Scenario Outline: Reject invalid transfer records
    Given I attempt to create a transfer with reference "<reference>" currency "<currency>" amount "<amount>"
    Then the transfer should be rejected with an illegal argument

    Examples:
      | reference | currency | amount |
      |            | INR      | 10.00  |
      | TX-201    | inr      | 10.00  |
      | TX-202    | INR      | 0.00   |
      | TX-203    | INR      | -1.00  |
