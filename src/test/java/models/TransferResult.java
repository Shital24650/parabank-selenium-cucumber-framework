package models;

/** Result of a successful same-currency transfer between immutable accounts. */
public record TransferResult(BankAccount source, BankAccount destination) {
}
