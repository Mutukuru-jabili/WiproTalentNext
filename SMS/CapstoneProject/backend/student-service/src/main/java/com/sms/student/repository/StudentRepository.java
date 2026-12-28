package com.sms.student.repository;
import com.sms.student.entity.Student;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long u);
}
