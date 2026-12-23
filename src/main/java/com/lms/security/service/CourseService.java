package com.lms.security.service;

import com.lms.security.dto.Dtos.CourseView;
import com.lms.security.entity.Course;
import com.lms.security.exception.ApiException;
import com.lms.security.repository.CourseRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class CourseService {
    private final CourseRepository courses;
    public CourseService(CourseRepository courses) { this.courses = courses; }

    public List<CourseView> all() { return courses.findAll().stream().map(CourseView::of).toList(); }
    public CourseView create(String title) { return CourseView.of(courses.save(new Course(title))); }
    public void delete(Long id) {
        if (!courses.existsById(id)) throw new ApiException(HttpStatus.NOT_FOUND, "Course not found");
        courses.deleteById(id);
    }
}
