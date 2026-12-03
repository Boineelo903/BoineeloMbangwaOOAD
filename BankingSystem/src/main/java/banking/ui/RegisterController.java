package banking.ui;

import banking.dao.CustomerDAO;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegisterController {
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    private final CustomerDAO customerDAO = new CustomerDAO();

    @FXML
    private void handleRegister() {
        String name = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("All fields are required.");
            return;
        }
        try {
            customerDAO.registerCustomer(name, email, password);
            Navigator.navigateTo("/fxml/Login.fxml", "Login");
        } catch (Exception e) {
            statusLabel.setText("Registration failed: " + e.getMessage());
        }
    }

    @FXML
    private void goToLogin() {
        Navigator.navigateTo("/fxml/Login.fxml", "Login");
    }
}
