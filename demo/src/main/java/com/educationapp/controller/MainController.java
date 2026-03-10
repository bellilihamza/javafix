package com.educationapp.controller;

import com.educationapp.model.User;
import com.educationapp.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML private AnchorPane contentArea;
    @FXML private Button btnUsers;
    @FXML private Button btnEnroll;
    @FXML private Button btnQuiz;

    @FXML
    public void initialize() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        boolean isAdmin = SessionManager.getInstance().isAdmin();
        boolean isProf = currentUser != null && "professeur".equalsIgnoreCase(currentUser.getRole());
        boolean isStudent = currentUser != null && "etudiant".equalsIgnoreCase(currentUser.getRole());

        // Admin-only buttons
        if (!isAdmin) {
            btnUsers.setVisible(false);
            btnUsers.setManaged(false);
            btnEnroll.setVisible(false);
            btnEnroll.setManaged(false);
        }
        // Quiz button: only for professor and student (not admin)
        if (isAdmin) {
            btnQuiz.setVisible(false);
            btnQuiz.setManaged(false);
        }
        // Default view
        if (isStudent) {
            showCourses();
        } else if (isProf) {
            showCourses();
        } else {
            showCourses();
        }
    }

    @FXML
    private void showUsers() {
        if (!SessionManager.getInstance().isAdmin()) return;
        loadView("/users.fxml");
    }

    @FXML
    private void showCourses() {
        loadView("/courses.fxml");
    }

    @FXML
    private void showQuiz() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser == null) return;
        String role = currentUser.getRole();
        if ("professeur".equalsIgnoreCase(role)) {
            loadView("/create_quiz.fxml");
        } else if ("etudiant".equalsIgnoreCase(role)) {
            loadView("/take_quiz.fxml");
        }
    }

    @FXML
    private void showEnrollments() {
        if (!SessionManager.getInstance().isAdmin()) return;
        loadView("/enrollment.fxml");
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().setCurrentUser(null);
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setTitle("Connexion");
            stage.setScene(new Scene(root, 400, 300));
            stage.show();
        } catch (IOException e) {
            System.err.println("Erreur déconnexion : " + e.getMessage());
        }
    }

    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node view = loader.load();
            AnchorPane.setTopAnchor(view, 0.0);
            AnchorPane.setBottomAnchor(view, 0.0);
            AnchorPane.setLeftAnchor(view, 0.0);
            AnchorPane.setRightAnchor(view, 0.0);
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            System.err.println("Erreur chargement vue : " + e.getMessage());
        }
    }
}
