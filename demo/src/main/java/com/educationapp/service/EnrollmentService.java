package com.educationapp.service;

import com.educationapp.model.Course;
import com.educationapp.model.Enrollment;
import com.educationapp.repository.EnrollmentRepository;

import java.util.List;

public class EnrollmentService {

    private EnrollmentRepository repo = new EnrollmentRepository();

    public void enroll(int studentId, int courseId) {
        repo.enroll(studentId, courseId);
    }

    public void unenroll(int enrollmentId) {
        repo.unenroll(enrollmentId);
    }

    public List<Enrollment> getAllEnrollments() {
        return repo.findAll();
    }

    public List<Course> getCoursesByStudent(int studentId) {
        return repo.findCoursesByStudent(studentId);
    }
}
