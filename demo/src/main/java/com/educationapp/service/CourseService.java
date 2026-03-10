package com.educationapp.service;

import com.educationapp.model.Course;
import com.educationapp.repository.CourseRepository;

import java.util.List;

public class CourseService {

    private CourseRepository courseRepository;

    public CourseService() {
        this.courseRepository = new CourseRepository();
    }

    public void addCourse(Course course) {
        if (course.getTitle() == null || course.getTitle().isEmpty()) {
            throw new IllegalArgumentException("Le titre ne peut pas être vide.");
        }
        courseRepository.add(course);
    }

    public void updateCourse(Course course) {
        courseRepository.update(course);
    }

    public void deleteCourse(int id) {
        courseRepository.delete(id);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }
}
