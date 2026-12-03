package banking.dao;

import banking.config.DatabaseConnection;
import banking.model.Customer;
import banking.util.PasswordUtil;

import java.sql.*;
import java.util.Optional;

public class CustomerDAO {

    public boolean registerCustomer(String fullName, String email, String plainPassword) throws SQLException {
        String sql = "INSERT INTO customers (full_name, email, password_hash) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, fullName);
            stmt.setString(2, email);
            stmt.setString(3, PasswordUtil.hashPassword(plainPassword));
            return stmt.executeUpdate() > 0;
        }
    }

    public Optional<Customer> authenticate(String email, String plainPassword) throws SQLException {
        String sql = "SELECT id, full_name, email, password_hash FROM customers WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String hash = rs.getString("password_hash");
                    if (PasswordUtil.verifyPassword(plainPassword, hash)) {
                        return Optional.of(new Customer(
                                rs.getInt("id"),
                                rs.getString("full_name"),
                                rs.getString("email"),
                                hash
                        ));
                    }
                }
            }
        }
        return Optional.empty();
    }
}
