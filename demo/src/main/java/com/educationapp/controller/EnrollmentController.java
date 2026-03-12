package com.educationapp.controller;

import com.educationapp.model.Course;
import com.educationapp.model.Enrollment;
import com.educationapp.model.User;
import com.educationapp.service.CourseService;
import com.educationapp.service.EnrollmentService;
import com.educationapp.service.UserService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class EnrollmentController implements Initializable {

    @FXML private ComboBox<User> studentCombo;
    @FXML private ComboBox<Course> courseCombo;
    @FXML private TextField searchField;
    @FXML private TableView<Enrollment> enrollmentTable;
    @FXML private TableColumn<Enrollment, Integer> colId;
    @FXML private TableColumn<Enrollment, String> colStudent;
    @FXML private TableColumn<Enrollment, String> colCourse;
    @FXML private Label messageLabel;

    private EnrollmentService enrollmentService = new EnrollmentService();
    private UserService userService = new UserService();
    private CourseService courseService = new CourseService();
    private ObservableList<Enrollment> masterData = FXCollections.observableArrayList();
    private FilteredList<Enrollment> filteredData;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colStudent.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        colCourse.setCellValueFactory(new PropertyValueFactory<>("courseTitle"));

        // Student combo: show name
        studentCombo.setConverter(new StringConverter<User>() {
            @Override public String toString(User u) { return u == null ? "" : u.getName(); }
            @Override public User fromString(String s) { return null; }
        });

        // Course combo: show title
        courseCombo.setConverter(new StringConverter<Course>() {
            @Override public String toString(Course c) { return c == null ? "" : c.getTitle(); }
            @Override public Course fromString(String s) { return null; }
        });

        // Setup filtered list
        filteredData = new FilteredList<>(masterData, p -> true);
        SortedList<Enrollment> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(enrollmentTable.comparatorProperty());
        enrollmentTable.setItems(sortedData);

        // Search listener
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredData.setPredicate(enrollment -> {
                if (newVal == null || newVal.isEmpty()) return true;
                String lower = newVal.toLowerCase();
                return enrollment.getStudentName().toLowerCase().contains(lower)
                    || enrollment.getCourseTitle().toLowerCase().contains(lower);
            });
        });

        loadDropdowns();
        loadEnrollments();
    }

    private void loadDropdowns() {
        List<User> students = userService.getEtudiants();
        studentCombo.setItems(FXCollections.observableArrayList(students));

        List<Course> courses = courseService.getAllCourses();
        courseCombo.setItems(FXCollections.observableArrayList(courses));
    }

    private void loadEnrollments() {
        masterData.setAll(enrollmentService.getAllEnrollments());
    }

    @FXML
    private void handleEnroll() {
        User student = studentCombo.getValue();
        Course course = courseCombo.getValue();
        if (student == null || course == null) {
            showMessage("Veuillez sélectionner un étudiant et un cours.", false);
            return;
        }
        enrollmentService.enroll(student.getId(), course.getId());
        showMessage("Étudiant inscrit avec succès.", true);
        loadEnrollments();
    }

    @FXML
    private void handleUnenroll() {
        Enrollment selected = enrollmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Veuillez sélectionner une inscription.", false);
            return;
        }
        enrollmentService.unenroll(selected.getId());
        showMessage("Inscription supprimée.", true);
        loadEnrollments();
    }

    @FXML
    private void handleRefresh() {
        loadDropdowns();
        loadEnrollments();
        showMessage("Liste actualisée.", true);
    }

    private void showMessage(String msg, boolean success) {
        messageLabel.setText(msg);
        messageLabel.setStyle(success ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
    }
}
