package com.sms.course.repository;
import com.sms.course.entity.Enrollment;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByStudentId(Long s); List<Enrollment> findByCourseId(Long c); boolean existsByStudentIdAndCourseId(Long s, Long c);
}
