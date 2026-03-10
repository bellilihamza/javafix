package com.educationapp.controller;

import com.educationapp.model.*;
import com.educationapp.service.CourseService;
import com.educationapp.service.QuizService;
import com.educationapp.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class CreateQuizController implements Initializable {

    @FXML private ComboBox<Course> courseCombo;
    @FXML private TextField quizTitleField;
    @FXML private Label selectedQuizLabel;
    @FXML private TextArea questionField;
    @FXML private TextField ans1Field, ans2Field, ans3Field, ans4Field;
    @FXML private RadioButton ans1Radio, ans2Radio, ans3Radio, ans4Radio;
    @FXML private TableView<Quiz> quizTable;
    @FXML private TableColumn<Quiz, Integer> colQuizId;
    @FXML private TableColumn<Quiz, String> colQuizTitle;
    @FXML private TableColumn<Quiz, String> colQuizCourse;
    @FXML private Label messageLabel;

    private QuizService quizService = new QuizService();
    private CourseService courseService = new CourseService();
    private ToggleGroup correctGroup = new ToggleGroup();
    private Quiz selectedQuiz = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colQuizId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colQuizTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colQuizCourse.setCellValueFactory(new PropertyValueFactory<>("courseTitle"));

        // Radio group
        ans1Radio.setToggleGroup(correctGroup);
        ans2Radio.setToggleGroup(correctGroup);
        ans3Radio.setToggleGroup(correctGroup);
        ans4Radio.setToggleGroup(correctGroup);
        ans1Radio.setSelected(true);

        // Course combo: show courses taught by this professor
        courseCombo.setConverter(new StringConverter<Course>() {
            @Override public String toString(Course c) { return c == null ? "" : c.getTitle(); }
            @Override public Course fromString(String s) { return null; }
        });

        User currentUser = SessionManager.getInstance().getCurrentUser();
        List<Course> courses;
        if (currentUser != null && "professeur".equalsIgnoreCase(currentUser.getRole())) {
            courses = courseService.getAllCourses().stream()
                .filter(c -> currentUser.getName().equals(c.getTeacher()))
                .collect(java.util.stream.Collectors.toList());
        } else {
            courses = courseService.getAllCourses();
        }
        courseCombo.setItems(FXCollections.observableArrayList(courses));

        // Listen to quiz table selection
        quizTable.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                selectedQuiz = sel;
                selectedQuizLabel.setText("Quiz sélectionné : " + sel.getTitle());
            }
        });

        loadQuizzes();
    }

    private void loadQuizzes() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        List<Quiz> quizzes;
        if (currentUser != null && "professeur".equalsIgnoreCase(currentUser.getRole())) {
            quizzes = quizService.getQuizzesByTeacher(currentUser.getName());
        } else {
            quizzes = quizService.getAllQuizzes();
        }
        quizTable.setItems(FXCollections.observableArrayList(quizzes));
    }

    @FXML
    private void handleCreateQuiz() {
        Course course = courseCombo.getValue();
        String title = quizTitleField.getText().trim();
        if (course == null || title.isEmpty()) {
            showMessage("Veuillez sélectionner un cours et saisir un titre.", false);
            return;
        }
        Quiz quiz = new Quiz(title, course.getId());
        int quizId = quizService.createQuiz(quiz);
        if (quizId > 0) {
            quiz.setId(quizId);
            quiz.setCourseTitle(course.getTitle());
            selectedQuiz = quiz;
            selectedQuizLabel.setText("Quiz sélectionné : " + quiz.getTitle());
            showMessage("Quiz créé. Ajoutez maintenant des questions.", true);
            quizTitleField.clear();
            loadQuizzes();
        } else {
            showMessage("Erreur lors de la création du quiz.", false);
        }
    }

    @FXML
    private void handleAddQuestion() {
        if (selectedQuiz == null) {
            showMessage("Veuillez d'abord créer ou sélectionner un quiz.", false);
            return;
        }
        String qText = questionField.getText().trim();
        String a1 = ans1Field.getText().trim();
        String a2 = ans2Field.getText().trim();
        String a3 = ans3Field.getText().trim();
        String a4 = ans4Field.getText().trim();
        if (qText.isEmpty() || a1.isEmpty() || a2.isEmpty() || a3.isEmpty() || a4.isEmpty()) {
            showMessage("Veuillez remplir la question et les 4 réponses.", false);
            return;
        }

        int questionId = quizService.addQuestion(new Question(selectedQuiz.getId(), qText));
        if (questionId < 0) {
            showMessage("Erreur lors de l'ajout de la question.", false);
            return;
        }

        RadioButton selected = (RadioButton) correctGroup.getSelectedToggle();
        quizService.addAnswer(new Answer(questionId, a1, selected == ans1Radio));
        quizService.addAnswer(new Answer(questionId, a2, selected == ans2Radio));
        quizService.addAnswer(new Answer(questionId, a3, selected == ans3Radio));
        quizService.addAnswer(new Answer(questionId, a4, selected == ans4Radio));

        showMessage("Question ajoutée avec succès.", true);
        questionField.clear();
        ans1Field.clear(); ans2Field.clear(); ans3Field.clear(); ans4Field.clear();
        ans1Radio.setSelected(true);
    }

    @FXML
    private void handleDeleteQuiz() {
        Quiz sel = quizTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showMessage("Veuillez sélectionner un quiz.", false);
            return;
        }
        quizService.deleteQuiz(sel.getId());
        if (selectedQuiz != null && selectedQuiz.getId() == sel.getId()) {
            selectedQuiz = null;
            selectedQuizLabel.setText("Quiz sélectionné : (aucun)");
        }
        showMessage("Quiz supprimé.", true);
        loadQuizzes();
    }

    @FXML
    private void handleRefresh() {
        loadQuizzes();
        showMessage("Actualisé.", true);
    }

    private void showMessage(String msg, boolean success) {
        messageLabel.setText(msg);
        messageLabel.setStyle(success ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
    }
}
