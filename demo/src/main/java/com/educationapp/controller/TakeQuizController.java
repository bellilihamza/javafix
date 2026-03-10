package com.educationapp.controller;

import com.educationapp.model.*;
import com.educationapp.service.QuizService;
import com.educationapp.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.*;

public class TakeQuizController implements Initializable {

    @FXML private VBox selectionPane;
    @FXML private TableView<Quiz> quizTable;
    @FXML private TableColumn<Quiz, Integer> colId;
    @FXML private TableColumn<Quiz, String> colTitle;
    @FXML private TableColumn<Quiz, String> colCourse;
    @FXML private VBox quizPane;
    @FXML private Label quizTitleLabel;
    @FXML private VBox questionsContainer;
    @FXML private VBox resultPane;
    @FXML private Label resultLabel;
    @FXML private Label messageLabel;

    private QuizService quizService = new QuizService();
    private Quiz currentQuiz;
    // Map questionId -> ToggleGroup
    private Map<Integer, ToggleGroup> toggleGroups = new LinkedHashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colCourse.setCellValueFactory(new PropertyValueFactory<>("courseTitle"));
        loadQuizzes();
    }

    private void loadQuizzes() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        List<Quiz> quizzes;
        if (currentUser != null && "etudiant".equalsIgnoreCase(currentUser.getRole())) {
            quizzes = quizService.getQuizzesForStudent(currentUser.getId());
        } else {
            quizzes = quizService.getAllQuizzes();
        }
        quizTable.setItems(FXCollections.observableArrayList(quizzes));
    }

    @FXML
    private void handleStartQuiz() {
        Quiz selected = quizTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Veuillez sélectionner un quiz.");
            return;
        }
        currentQuiz = quizService.getQuizWithQuestions(selected.getId());
        if (currentQuiz == null || currentQuiz.getQuestions().isEmpty()) {
            messageLabel.setText("Ce quiz ne contient pas encore de questions.");
            return;
        }

        // Build dynamic question UI
        questionsContainer.getChildren().clear();
        toggleGroups.clear();
        int qNum = 1;
        for (Question question : currentQuiz.getQuestions()) {
            VBox qBox = new VBox(6);
            qBox.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-padding: 8;");
            Label qLabel = new Label(qNum + ". " + question.getQuestionText());
            qLabel.setStyle("-fx-font-weight: bold;");
            qLabel.setWrapText(true);
            qBox.getChildren().add(qLabel);

            ToggleGroup tg = new ToggleGroup();
            toggleGroups.put(question.getId(), tg);
            for (Answer answer : question.getAnswers()) {
                RadioButton rb = new RadioButton(answer.getAnswerText());
                rb.setUserData(answer);
                rb.setToggleGroup(tg);
                rb.setWrapText(true);
                qBox.getChildren().add(rb);
            }
            questionsContainer.getChildren().add(qBox);
            qNum++;
        }

        quizTitleLabel.setText("Quiz : " + currentQuiz.getTitle());
        selectionPane.setVisible(false);
        selectionPane.setManaged(false);
        resultPane.setVisible(false);
        resultPane.setManaged(false);
        quizPane.setVisible(true);
        quizPane.setManaged(true);
        messageLabel.setText("");
    }

    @FXML
    private void handleSubmit() {
        // Check all questions answered
        for (Map.Entry<Integer, ToggleGroup> entry : toggleGroups.entrySet()) {
            if (entry.getValue().getSelectedToggle() == null) {
                messageLabel.setText("Veuillez répondre à toutes les questions.");
                return;
            }
        }

        int score = 0;
        int total = currentQuiz.getQuestions().size();
        for (Map.Entry<Integer, ToggleGroup> entry : toggleGroups.entrySet()) {
            Toggle selected = entry.getValue().getSelectedToggle();
            if (selected != null) {
                Answer answer = (Answer) selected.getUserData();
                if (answer.isCorrect()) score++;
            }
        }

        // Save result
        User currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser != null) {
            quizService.saveResult(new QuizResult(currentQuiz.getId(), currentUser.getId(), score, total));
        }

        // Show result
        quizPane.setVisible(false);
        quizPane.setManaged(false);
        resultLabel.setText("Résultat : " + score + " / " + total +
            "  (" + Math.round(score * 100.0 / total) + "%)");
        resultPane.setVisible(true);
        resultPane.setManaged(true);
        messageLabel.setText("");
    }

    @FXML
    private void handleBack() {
        resultPane.setVisible(false);
        resultPane.setManaged(false);
        loadQuizzes();
        selectionPane.setVisible(true);
        selectionPane.setManaged(true);
        currentQuiz = null;
    }
}
