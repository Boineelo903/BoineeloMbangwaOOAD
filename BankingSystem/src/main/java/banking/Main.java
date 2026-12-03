package banking;

import banking.config.DatabaseConnection;
import banking.ui.Navigator;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        DatabaseConnection.initializeDatabase();
        Navigator.setPrimaryStage(primaryStage);
        primaryStage.setTitle("Banking System");
        Navigator.navigateTo("/fxml/Login.fxml", "Login");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}