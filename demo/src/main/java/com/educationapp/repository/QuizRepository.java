package com.educationapp.repository;

import com.educationapp.model.Answer;
import com.educationapp.model.Question;
import com.educationapp.model.Quiz;
import com.educationapp.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuizRepository {

    private Connection connection;

    public QuizRepository() {
        this.connection = DatabaseConnection.getConnection();
    }

    /** Create a quiz and return its generated id */
    public int saveQuiz(Quiz quiz) {
        String sql = "INSERT INTO quizzes (title, course_id) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, quiz.getTitle());
            ps.setInt(2, quiz.getCourseId());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erreur création quiz : " + e.getMessage());
        }
        return -1;
    }

    /** Create a question and return its generated id */
    public int saveQuestion(Question question) {
        String sql = "INSERT INTO questions (quiz_id, question_text) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, question.getQuizId());
            ps.setString(2, question.getQuestionText());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erreur création question : " + e.getMessage());
        }
        return -1;
    }

    /** Save an answer */
    public void saveAnswer(Answer answer) {
        String sql = "INSERT INTO answers (question_id, answer_text, is_correct) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, answer.getQuestionId());
            ps.setString(2, answer.getAnswerText());
            ps.setInt(3, answer.isCorrect() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur création réponse : " + e.getMessage());
        }
    }

    /** Get all quizzes with course title */
    public List<Quiz> findAll() {
        List<Quiz> list = new ArrayList<>();
        String sql = "SELECT q.id, q.title, q.course_id, c.title AS course_title " +
                     "FROM quizzes q JOIN courses c ON c.id = q.course_id";
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Quiz(rs.getInt("id"), rs.getString("title"),
                    rs.getInt("course_id"), rs.getString("course_title")));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture quizzes : " + e.getMessage());
        }
        return list;
    }

    /** Get quizzes for courses taught by a professor name */
    public List<Quiz> findByTeacher(String teacherName) {
        List<Quiz> list = new ArrayList<>();
        String sql = "SELECT q.id, q.title, q.course_id, c.title AS course_title " +
                     "FROM quizzes q JOIN courses c ON c.id = q.course_id " +
                     "WHERE c.teacher = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, teacherName);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Quiz(rs.getInt("id"), rs.getString("title"),
                    rs.getInt("course_id"), rs.getString("course_title")));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture quizzes prof : " + e.getMessage());
        }
        return list;
    }

    /** Get quizzes available to a student (for their enrolled courses) */
    public List<Quiz> findByStudentEnrollments(int studentId) {
        List<Quiz> list = new ArrayList<>();
        String sql = "SELECT q.id, q.title, q.course_id, c.title AS course_title " +
                     "FROM quizzes q JOIN courses c ON c.id = q.course_id " +
                     "JOIN enrollments e ON e.course_id = q.course_id " +
                     "WHERE e.student_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Quiz(rs.getInt("id"), rs.getString("title"),
                    rs.getInt("course_id"), rs.getString("course_title")));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture quizzes étudiant : " + e.getMessage());
        }
        return list;
    }

    /** Load a quiz with all its questions and answers */
    public Quiz findWithQuestions(int quizId) {
        Quiz quiz = null;
        String sqlQuiz = "SELECT q.id, q.title, q.course_id, c.title AS course_title " +
                         "FROM quizzes q JOIN courses c ON c.id = q.course_id WHERE q.id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sqlQuiz)) {
            ps.setInt(1, quizId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                quiz = new Quiz(rs.getInt("id"), rs.getString("title"),
                    rs.getInt("course_id"), rs.getString("course_title"));
            }
        } catch (SQLException e) {
            System.err.println("Erreur chargement quiz : " + e.getMessage());
            return null;
        }
        if (quiz == null) return null;

        // Load questions
        String sqlQ = "SELECT id, quiz_id, question_text FROM questions WHERE quiz_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sqlQ)) {
            ps.setInt(1, quizId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Question q = new Question(rs.getInt("id"), rs.getInt("quiz_id"), rs.getString("question_text"));
                // Load answers for this question
                String sqlA = "SELECT id, question_id, answer_text, is_correct FROM answers WHERE question_id = ?";
                try (PreparedStatement ps2 = connection.prepareStatement(sqlA)) {
                    ps2.setInt(1, q.getId());
                    ResultSet rs2 = ps2.executeQuery();
                    while (rs2.next()) {
                        q.getAnswers().add(new Answer(rs2.getInt("id"), rs2.getInt("question_id"),
                            rs2.getString("answer_text"), rs2.getInt("is_correct") == 1));
                    }
                }
                quiz.getQuestions().add(q);
            }
        } catch (SQLException e) {
            System.err.println("Erreur chargement questions : " + e.getMessage());
        }
        return quiz;
    }

    public void deleteQuiz(int quizId) {
        String sql = "DELETE FROM quizzes WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, quizId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur suppression quiz : " + e.getMessage());
        }
    }
}
