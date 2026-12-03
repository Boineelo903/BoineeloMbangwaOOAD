package banking.model;

public record TransactionRecord(int id, int accountId, String type, double amount, String timestamp) {}
