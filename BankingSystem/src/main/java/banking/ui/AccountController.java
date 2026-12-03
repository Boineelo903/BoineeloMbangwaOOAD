package banking.ui;

import banking.dao.AccountDAO;
import banking.model.Account;
import banking.session.AppSession;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class AccountController {
    @FXML private Label welcomeLabel;
    @FXML private ComboBox<String> accountTypeCombo;
    @FXML private TextField accountNumberField;
    @FXML private TextField amountField;
    @FXML private ListView<String> accountListView;
    @FXML private Label statusLabel;

    private final AccountDAO accountDAO = new AccountDAO();

    @FXML
    public void initialize() {
        accountTypeCombo.setItems(FXCollections.observableArrayList("SAVINGS", "CHEQUE", "INVESTMENT"));
        accountTypeCombo.getSelectionModel().selectFirst();
        if (AppSession.getCurrentCustomer() != null) {
            welcomeLabel.setText("Welcome, " + AppSession.getCurrentCustomer().getFullName());
            refreshAccounts();
        }
    }

    @FXML
    private void handleCreateAccount() {
        try {
            int customerId = AppSession.getCurrentCustomer().getId();
            String type = accountTypeCombo.getValue();
            String accNum = accountNumberField.getText().trim();
            double initial = amountField.getText().isBlank() ? 0.0 : Double.parseDouble(amountField.getText().trim());
            accountDAO.createAccount(customerId, accNum, type, initial);
            statusLabel.setText("Account created.");
            refreshAccounts();
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleDeposit() {
        mutateSelectedAccount(true);
    }

    @FXML
    private void handleWithdraw() {
        mutateSelectedAccount(false);
    }

    private void mutateSelectedAccount(boolean isDeposit) {
        try {
            int index = accountListView.getSelectionModel().getSelectedIndex();
            List<Account> accounts = accountDAO.getAccountsByCustomer(AppSession.getCurrentCustomer().getId());
            if (index < 0 || index >= accounts.size()) {
                statusLabel.setText("Select an account first.");
                return;
            }
            Account selected = accounts.get(index);
            double amount = Double.parseDouble(amountField.getText().trim());
            if (isDeposit) {
                selected.deposit(amount);
                accountDAO.updateBalance(selected.getId(), selected.getBalance(), "DEPOSIT", amount);
                statusLabel.setText("Deposited " + amount);
            } else {
                selected.withdraw(amount);
                accountDAO.updateBalance(selected.getId(), selected.getBalance(), "WITHDRAW", amount);
                statusLabel.setText("Withdrew " + amount);
            }
            refreshAccounts();
        } catch (Exception e) {
            statusLabel.setText("Transaction error: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        AppSession.clear();
        Navigator.navigateTo("/fxml/Login.fxml", "Login");
    }

    private void refreshAccounts() {
        try {
            List<Account> accounts = accountDAO.getAccountsByCustomer(AppSession.getCurrentCustomer().getId());
            List<String> lines = accounts.stream()
                    .map(a -> a.getAccountType() + " #" + a.getAccountNumber() + " — Balance: " + String.format("%.2f", a.getBalance()))
                    .toList();
            accountListView.setItems(FXCollections.observableArrayList(lines));
        } catch (Exception e) {
            statusLabel.setText("Failed to load accounts: " + e.getMessage());
        }
    }
}
