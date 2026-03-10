package com.educationapp.repository;

import com.educationapp.model.Course;
import com.educationapp.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseRepository {

    private Connection connection;

    public CourseRepository() {
        this.connection = DatabaseConnection.getConnection();
    }

    public void add(Course course) {
        String sql = "INSERT INTO courses (title, description, teacher) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, course.getTitle());
            ps.setString(2, course.getDescription());
            ps.setString(3, course.getTeacher());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur ajout cours : " + e.getMessage());
        }
    }

    public void update(Course course) {
        String sql = "UPDATE courses SET title=?, description=?, teacher=? WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, course.getTitle());
            ps.setString(2, course.getDescription());
            ps.setString(3, course.getTeacher());
            ps.setInt(4, course.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur modification cours : " + e.getMessage());
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM courses WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur suppression cours : " + e.getMessage());
        }
    }

    public List<Course> findAll() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                courses.add(new Course(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("teacher")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture cours : " + e.getMessage());
        }
        return courses;
    }
}
