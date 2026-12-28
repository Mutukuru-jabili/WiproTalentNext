package com.sms.result.repository;
import com.sms.result.entity.Result;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByStudentId(Long s); Optional<Result> findByStudentIdAndCourseId(Long s, Long c);
}
