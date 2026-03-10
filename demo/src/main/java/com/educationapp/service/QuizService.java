package com.educationapp.service;

import com.educationapp.model.*;
import com.educationapp.repository.QuizRepository;
import com.educationapp.repository.QuizResultRepository;

import java.util.List;

public class QuizService {

    private QuizRepository quizRepo = new QuizRepository();
    private QuizResultRepository resultRepo = new QuizResultRepository();

    /** Create quiz with its questions and answers */
    public int createQuiz(Quiz quiz) {
        return quizRepo.saveQuiz(quiz);
    }

    public int addQuestion(Question question) {
        return quizRepo.saveQuestion(question);
    }

    public void addAnswer(Answer answer) {
        quizRepo.saveAnswer(answer);
    }

    public List<Quiz> getAllQuizzes() {
        return quizRepo.findAll();
    }

    public List<Quiz> getQuizzesByTeacher(String teacherName) {
        return quizRepo.findByTeacher(teacherName);
    }

    public List<Quiz> getQuizzesForStudent(int studentId) {
        return quizRepo.findByStudentEnrollments(studentId);
    }

    public Quiz getQuizWithQuestions(int quizId) {
        return quizRepo.findWithQuestions(quizId);
    }

    public void deleteQuiz(int quizId) {
        quizRepo.deleteQuiz(quizId);
    }

    public void saveResult(QuizResult result) {
        resultRepo.save(result);
    }
}
