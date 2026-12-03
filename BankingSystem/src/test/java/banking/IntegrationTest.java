package banking;

import banking.config.DatabaseConnection;
import banking.dao.AccountDAO;
import banking.dao.CustomerDAO;
import banking.model.Account;
import banking.model.Customer;

import java.util.List;
import java.util.Optional;

public class IntegrationTest {
    public static void main(String[] args) throws Exception {
        DatabaseConnection.initializeDatabase();

        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO();

        String email = "test_" + System.currentTimeMillis() + "@example.com";
        boolean registered = customerDAO.registerCustomer("Test User", email, "Secret123!");
        System.out.println("Registered: " + registered);

        Optional<Customer> loggedIn = customerDAO.authenticate(email, "Secret123!");
        if (loggedIn.isEmpty()) {
            throw new AssertionError("Authentication failed");
        }

        Customer user = loggedIn.get();
        Account created = accountDAO.createAccount(user.getId(), "ACC-" + System.currentTimeMillis(), "SAVINGS", 500.0);
        created.deposit(250.0);
        accountDAO.updateBalance(created.getId(), created.getBalance(), "DEPOSIT", 250.0);

        List<Account> accounts = accountDAO.getAccountsByCustomer(user.getId());
        System.out.println("Accounts count: " + accounts.size() + ", Balance: " + accounts.get(0).getBalance());
    }
}
