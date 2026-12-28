package com.sms.faculty.repository;
import com.sms.faculty.entity.Faculty;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FacultyRepository extends JpaRepository<Faculty, Long> {
    Optional<Faculty> findByUserId(Long u);
}
