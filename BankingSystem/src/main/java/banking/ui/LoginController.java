package banking.ui;

import banking.dao.CustomerDAO;
import banking.model.Customer;
import banking.session.AppSession;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.Optional;

public class LoginController {
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    private final CustomerDAO customerDAO = new CustomerDAO();

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        if (email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter email and password.");
            return;
        }
        try {
            Optional<Customer> customer = customerDAO.authenticate(email, password);
            if (customer.isPresent()) {
                AppSession.setCurrentCustomer(customer.get());
                Navigator.navigateTo("/fxml/AccountPage.fxml", "Account Dashboard");
            } else {
                statusLabel.setText("Invalid credentials.");
            }
        } catch (Exception e) {
            statusLabel.setText("Login error: " + e.getMessage());
        }
    }

    @FXML
    private void goToRegister() {
        Navigator.navigateTo("/fxml/Register.fxml", "Register");
    }
}
