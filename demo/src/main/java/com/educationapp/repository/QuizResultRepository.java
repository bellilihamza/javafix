package com.educationapp.repository;

import com.educationapp.model.QuizResult;
import com.educationapp.util.DatabaseConnection;

import java.sql.*;

public class QuizResultRepository {

    private Connection connection;

    public QuizResultRepository() {
        this.connection = DatabaseConnection.getConnection();
    }

    public void save(QuizResult result) {
        String sql = "INSERT INTO quiz_results (quiz_id, student_id, score, total) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, result.getQuizId());
            ps.setInt(2, result.getStudentId());
            ps.setInt(3, result.getScore());
            ps.setInt(4, result.getTotal());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur sauvegarde résultat : " + e.getMessage());
        }
    }
}
