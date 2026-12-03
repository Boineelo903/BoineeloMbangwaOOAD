package banking.dao;

import banking.config.DatabaseConnection;
import banking.model.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public Account createAccount(int customerId, String accountNumber, String accountType, double initialDeposit) throws SQLException {
        String insertSql = "INSERT INTO accounts (customer_id, account_number, account_type, balance) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, customerId);
            stmt.setString(2, accountNumber);
            stmt.setString(3, accountType);
            stmt.setDouble(4, initialDeposit);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : 0;
                Account acc = mapAccount(id, customerId, accountNumber, accountType, initialDeposit);
                if (initialDeposit > 0) {
                    recordTransaction(id, "DEPOSIT", initialDeposit);
                }
                return acc;
            }
        }
    }

    public List<Account> getAccountsByCustomer(int customerId) throws SQLException {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT id, customer_id, account_number, account_type, balance FROM accounts WHERE customer_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapAccount(
                            rs.getInt("id"),
                            rs.getInt("customer_id"),
                            rs.getString("account_number"),
                            rs.getString("account_type"),
                            rs.getDouble("balance")
                    ));
                }
            }
        }
        return accounts;
    }

    public void updateBalance(int accountId, double newBalance, String txType, double amount) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, newBalance);
            stmt.setInt(2, accountId);
            stmt.executeUpdate();
        }
        recordTransaction(accountId, txType, amount);
    }

    private void recordTransaction(int accountId, String type, double amount) throws SQLException {
        String sql = "INSERT INTO transactions (account_id, type, amount, timestamp) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, accountId);
            stmt.setString(2, type);
            stmt.setDouble(3, amount);
            stmt.setString(4, LocalDateTime.now().toString());
            stmt.executeUpdate();
        }
    }

    private Account mapAccount(int id, int customerId, String number, String type, double balance) {
        return switch (type.toUpperCase()) {
            case "CHEQUE" -> new ChequeAccount(id, customerId, number, balance);
            case "INVESTMENT" -> new InvestmentAccount(id, customerId, number, balance);
            default -> new SavingsAccount(id, customerId, number, balance);
        };
    }
}
