package com.educationapp.controller;

import com.educationapp.model.User;
import com.educationapp.service.UserService;
import com.educationapp.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.Optional;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private UserService userService = new UserService();

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Veuillez remplir tous les champs.");
            return;
        }

        Optional<User> result = userService.login(email, password);
        if (result.isPresent()) {
            SessionManager.getInstance().setCurrentUser(result.get());
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/main.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) emailField.getScene().getWindow();
                Scene scene = new Scene(root, 850, 650);
                scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
                stage.setTitle("Éducation App");
                stage.setScene(scene);
                stage.show();
            } catch (Exception e) {
                errorLabel.setText("Erreur chargement : " + e.getMessage());
            }
        } else {
            errorLabel.setText("Email ou mot de passe incorrect.");
        }
    }
}
