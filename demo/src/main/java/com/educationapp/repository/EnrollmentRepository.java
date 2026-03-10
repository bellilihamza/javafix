package com.educationapp.repository;

import com.educationapp.model.Course;
import com.educationapp.model.Enrollment;
import com.educationapp.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentRepository {

    private Connection connection;

    public EnrollmentRepository() {
        this.connection = DatabaseConnection.getConnection();
    }

    public void enroll(int studentId, int courseId) {
        String sql = "INSERT IGNORE INTO enrollments (student_id, course_id) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur inscription : " + e.getMessage());
        }
    }

    public void unenroll(int enrollmentId) {
        String sql = "DELETE FROM enrollments WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, enrollmentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur désinscription : " + e.getMessage());
        }
    }

    public List<Enrollment> findAll() {
        List<Enrollment> list = new ArrayList<>();
        String sql = "SELECT e.id, e.student_id, u.name AS student_name, e.course_id, c.title AS course_title " +
                     "FROM enrollments e " +
                     "JOIN users u ON u.id = e.student_id " +
                     "JOIN courses c ON c.id = e.course_id";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Enrollment(
                    rs.getInt("id"),
                    rs.getInt("student_id"),
                    rs.getString("student_name"),
                    rs.getInt("course_id"),
                    rs.getString("course_title")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture inscriptions : " + e.getMessage());
        }
        return list;
    }

    public List<Course> findCoursesByStudent(int studentId) {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.* FROM courses c " +
                     "JOIN enrollments e ON e.course_id = c.id " +
                     "WHERE e.student_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                courses.add(new Course(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("teacher")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erreur cours étudiant : " + e.getMessage());
        }
        return courses;
    }
}
