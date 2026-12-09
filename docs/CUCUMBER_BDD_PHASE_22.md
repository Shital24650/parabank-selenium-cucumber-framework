# Phase 22 — Advanced Cucumber / BDD

## Purpose

This phase adds focused, browser-free BDD examples for validation and reconciliation-style test data. All transfer records are synthetic; this is a learning exercise, not production banking software.

## BDD techniques demonstrated

- **Scenario Outline:** one readable business rule is executed with four invalid-input examples.
- **DataTables:** Gherkin tables provide transfer records and expected currency totals / duplicate references.
- **Scenario-scoped state:** step data is held on the PicoContainer-created step object, so scenarios do not share mutable test state.
- **Tag-based lifecycle:** the @unit tag prevents the browser hook from starting Chrome for these deterministic examples. Existing @api scenarios also remain browser-free.
- **Readable assertions:** expected outcomes are expressed in Gherkin tables rather than hidden in step-definition code.

## Run

```bash
# Run only Phase 22 BDD scenarios
mvn -B test -Dtest=TestRunner -Dcucumber.filter.tags="@phase22"

# Run the complete Cucumber suite
mvn -B test -Dtest=TestRunner
```

## Coverage

1. Build synthetic transfer records from a Gherkin DataTable.
2. Calculate exact BigDecimal totals grouped by currency.
3. Detect duplicate references and compare the sorted result with a Gherkin DataTable.
4. Reject a blank reference, malformed currency code, zero amount, and negative amount through a Scenario Outline.

## Limitations

The feature exercises the repository's Java transfer utility with in-memory synthetic records. It does not call a bank, perform payment processing, model currency conversion, or establish production reconciliation controls.
