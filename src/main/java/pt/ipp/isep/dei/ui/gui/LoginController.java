package pt.ipp.isep.dei.ui.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pt.ipp.isep.dei.controller.AuthenticationController;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.repository.Repositories;

public class LoginController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;

    private final AuthenticationController authCtrl = new AuthenticationController();

    @FXML
    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            ToastManager.show(emailField, "Please fill in your email and password.", ToastManager.Type.WARNING);
            return;
        }

        boolean ok = authCtrl.doLogin(email, password);
        if (!ok) {
            ToastManager.show(emailField, "Invalid credentials. Please check your email and password.", ToastManager.Type.ERROR);
            passwordField.clear();
            return;
        }

        User user = Repositories.getInstance().getUserRepository().findByEmail(email);
        SessionManager.getInstance().setCurrentUser(user);
        openMainLayout();
    }

    @FXML
    private void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/pt/ipp/isep/dei/ui/gui/RequestRegistration.fxml"));
            Scene scene = new Scene(loader.load(), 1280, 760);
            scene.getStylesheets().add(
                getClass().getResource("/pt/ipp/isep/dei/ui/gui/styles.css").toExternalForm());
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(scene);
        } catch (Exception e) {
            ToastManager.show(emailField, "Error loading registration form: " + e.getMessage(), ToastManager.Type.ERROR);
        }
    }

    private void openMainLayout() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/pt/ipp/isep/dei/ui/gui/MainLayout.fxml"));
            Scene scene = new Scene(loader.load(), 1280, 760);
            scene.getStylesheets().add(
                getClass().getResource("/pt/ipp/isep/dei/ui/gui/styles.css").toExternalForm());
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(scene);
        } catch (Exception e) {
            ToastManager.show(emailField, "Error loading the application: " + e.getMessage(), ToastManager.Type.ERROR);
        }
    }
}
