package com.educationapp.controller;

import com.educationapp.model.User;
import com.educationapp.service.UserService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ResourceBundle;

public class UserController implements Initializable {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField searchField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleCombo;
    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, Integer> colId;
    @FXML private TableColumn<User, String> colName;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colRole;
    @FXML private Label messageLabel;

    private UserService userService = new UserService();
    private ObservableList<User> masterData = FXCollections.observableArrayList();
    private FilteredList<User> filteredData;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        roleCombo.setItems(FXCollections.observableArrayList("etudiant", "professeur"));
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));

        // Setup filtered list
        filteredData = new FilteredList<>(masterData, p -> true);
        SortedList<User> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(userTable.comparatorProperty());
        userTable.setItems(sortedData);

        // Search listener
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredData.setPredicate(user -> {
                if (newVal == null || newVal.isEmpty()) return true;
                String lower = newVal.toLowerCase();
                return user.getName().toLowerCase().contains(lower)
                    || user.getEmail().toLowerCase().contains(lower)
                    || user.getRole().toLowerCase().contains(lower);
            });
        });

        loadUsers();

        // Fill fields when a row is selected
        userTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                nameField.setText(selected.getName());
                emailField.setText(selected.getEmail());
                passwordField.setText(selected.getPassword());
                roleCombo.setValue(selected.getRole());
            }
        });
    }

    private void loadUsers() {
        masterData.setAll(userService.getAllUsers());
    }

    @FXML
    private void handleAdd() {
        try {
            User user = new User(
                nameField.getText(),
                emailField.getText(),
                passwordField.getText(),
                roleCombo.getValue()
            );
            userService.addUser(user);
            showMessage("Utilisateur ajouté avec succès.", true);
            clearFields();
            loadUsers();
        } catch (Exception e) {
            showMessage("Erreur : " + e.getMessage(), false);
        }
    }

    @FXML
    private void handleUpdate() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Veuillez sélectionner un utilisateur.", false);
            return;
        }
        selected.setName(nameField.getText());
        selected.setEmail(emailField.getText());
        selected.setPassword(passwordField.getText());
        selected.setRole(roleCombo.getValue());
        userService.updateUser(selected);
        showMessage("Utilisateur modifié avec succès.", true);
        clearFields();
        loadUsers();
    }

    @FXML
    private void handleDelete() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Veuillez sélectionner un utilisateur.", false);
            return;
        }
        userService.deleteUser(selected.getId());
        showMessage("Utilisateur supprimé avec succès.", true);
        clearFields();
        loadUsers();
    }

    @FXML
    private void handleRefresh() {
        loadUsers();
        clearFields();
        showMessage("Liste actualisée.", true);
    }

    private void clearFields() {
        nameField.clear();
        emailField.clear();
        passwordField.clear();
        roleCombo.setValue(null);
    }

    private void showMessage(String msg, boolean success) {
        messageLabel.setText(msg);
        messageLabel.setStyle(success ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
    }
}
