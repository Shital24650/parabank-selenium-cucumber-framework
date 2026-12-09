# Phase 21 — Practical Java fundamentals for QA automation

## What this demonstrates

This exercise uses synthetic transfer records to practise Java 17 features in a small test-data utility. It is not production banking software.

- **Records and immutability:** `TransferRecord` is a Java 17 record with a compact constructor that validates its fields. Record equality and hash codes are value-based.
- **Enums:** `TransferStatus` restricts lifecycle values to a known set.
- **Collections and generics:** typed `List`, `Map`, and `Set` APIs avoid raw collections.
- **Streams and collectors:** filtering, grouping, reducing, and duplicate detection.
- **Optional:** lookup represents a missing transfer without returning null.
- **BigDecimal:** monetary totals avoid binary floating-point arithmetic.
- **Defensive copies:** returned collections are immutable and do not expose mutable input state.
- **Exceptions:** invalid values fail early with clear exception types.

## Run

```bash
mvn -B test -Dtest=unit.TransferTestDataTest
mvn -B test
```

## Coverage

Tests cover required-field validation, non-positive amounts, record equality/hash code, status filtering, present/missing lookup, per-currency decimal totals, duplicate references, immutable results, null input, and defensive-copy behavior.

## Limitations

All records are synthetic. The utility is deliberately small and educational; it does not implement payment processing, currency conversion, persistence, concurrency, or production ledger controls.
