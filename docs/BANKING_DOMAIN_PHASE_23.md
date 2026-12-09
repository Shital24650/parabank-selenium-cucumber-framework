# Phase 23 — Advanced Banking Domain Testing

## Purpose
This phase adds a small, deterministic banking-domain model to the test framework. It is test-only practice using synthetic accounts and transactions; it is not production banking software.

## Business rules covered
- Active accounts may receive deposits and make withdrawals.
- Frozen and closed accounts cannot transact.
- Amounts must be positive and use no more than two decimal places.
- Withdrawals and transfers cannot overdraw the source account.
- Transfers require different account numbers and matching currencies.
- Successful transfers debit and credit the same amount.
- Account balances cannot be negative.
- Immutable account values ensure a failed operation cannot partially mutate its input objects.

## Test coverage
- TestNG: deposits, withdrawals, exact-balance withdrawal, transfer debit/credit, total-balance preservation, zero/negative/excess-precision amounts, insufficient funds, currency mismatch, same-account transfer, frozen/closed accounts, and invalid account data.
- Cucumber: deposit/withdrawal lifecycle, successful transfer, insufficient-funds rejection, and frozen-account rejection.

## Run locally
Focused unit tests:
```bash
mvn -Dtest=BankingOperationsTest test
```

Focused BDD scenarios:
```bash
mvn -Dtest=TestRunner test
```

Full suite:
```bash
mvn test
```

## Limitations
- All account identifiers, balances, and transactions are synthetic.
- No live bank, real customer data, production ledger, interest, fees, FX, overdraft facility, settlement, or regulatory processing is integrated.
- This is a test-domain exercise, not evidence of commercial banking operations or production financial controls.
