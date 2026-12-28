package com.sms.attendance.repository;
import com.sms.attendance.entity.Attendance;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByStudentId(Long s); Optional<Attendance> findByStudentIdAndCourseIdAndAttendanceDate(Long s, Long c, java.time.LocalDate d);
}
