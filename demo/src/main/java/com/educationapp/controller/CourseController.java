package com.educationapp.controller;

import com.educationapp.model.Course;
import com.educationapp.model.User;
import com.educationapp.service.CourseService;
import com.educationapp.service.EnrollmentService;
import com.educationapp.service.UserService;
import com.educationapp.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.util.ResourceBundle;

public class CourseController implements Initializable {

    @FXML private GridPane formPane;
    @FXML private HBox buttonPane;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionField;
    @FXML private ComboBox<String> teacherField;
    @FXML private TableView<Course> courseTable;
    @FXML private TableColumn<Course, Integer> colId;
    @FXML private TableColumn<Course, String> colTitle;
    @FXML private TableColumn<Course, String> colDescription;
    @FXML private TableColumn<Course, String> colTeacher;
    @FXML private Label messageLabel;

    private CourseService courseService = new CourseService();
    private UserService userService = new UserService();
    private EnrollmentService enrollmentService = new EnrollmentService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colTeacher.setCellValueFactory(new PropertyValueFactory<>("teacher"));

        User currentUser = SessionManager.getInstance().getCurrentUser();
        boolean isStudent = currentUser != null && "etudiant".equalsIgnoreCase(currentUser.getRole());

        if (isStudent) {
            // Hide add/edit/delete form for students
            formPane.setVisible(false);
            formPane.setManaged(false);
            buttonPane.setVisible(false);
            buttonPane.setManaged(false);
        } else {
            loadProfesseurs();
            courseTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
                if (selected != null) {
                    titleField.setText(selected.getTitle());
                    descriptionField.setText(selected.getDescription());
                    teacherField.setValue(selected.getTeacher());
                }
            });
        }

        loadCourses();
    }

    private void loadProfesseurs() {
        teacherField.setItems(FXCollections.observableArrayList(userService.getProfesseurs()));
        // If the logged-in user is a professor, pre-select their name
        com.educationapp.model.User currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser != null && "professeur".equalsIgnoreCase(currentUser.getRole())) {
            teacherField.setValue(currentUser.getName());
        }
    }

    private void loadCourses() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        ObservableList<Course> list;
        if (currentUser != null && "etudiant".equalsIgnoreCase(currentUser.getRole())) {
            list = FXCollections.observableArrayList(enrollmentService.getCoursesByStudent(currentUser.getId()));
        } else {
            list = FXCollections.observableArrayList(courseService.getAllCourses());
        }
        courseTable.setItems(list);
    }

    @FXML
    private void handleAdd() {
        try {
            Course course = new Course(
                titleField.getText(),
                descriptionField.getText(),
                teacherField.getValue()
            );
            courseService.addCourse(course);
            showMessage("Cours ajouté avec succès.", true);
            clearFields();
            loadCourses();
        } catch (Exception e) {
            showMessage("Erreur : " + e.getMessage(), false);
        }
    }

    @FXML
    private void handleUpdate() {
        Course selected = courseTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Veuillez sélectionner un cours.", false);
            return;
        }
        selected.setTitle(titleField.getText());
        selected.setDescription(descriptionField.getText());
        selected.setTeacher(teacherField.getValue());
        courseService.updateCourse(selected);
        showMessage("Cours modifié avec succès.", true);
        clearFields();
        loadCourses();
    }

    @FXML
    private void handleDelete() {
        Course selected = courseTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Veuillez sélectionner un cours.", false);
            return;
        }
        courseService.deleteCourse(selected.getId());
        showMessage("Cours supprimé avec succès.", true);
        clearFields();
        loadCourses();
    }

    @FXML
    private void handleRefresh() {
        loadCourses();
        clearFields();
        showMessage("Liste actualisée.", true);
    }

    private void clearFields() {
        titleField.clear();
        descriptionField.clear();
        teacherField.setValue(null);
    }

    private void showMessage(String msg, boolean success) {
        messageLabel.setText(msg);
        messageLabel.setStyle(success ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
    }
}
