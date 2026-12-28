package com.sms.course.repository;
import com.sms.course.entity.Course;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CourseRepository extends JpaRepository<Course, Long> {
    
}
