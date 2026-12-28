package com.sms.attendance.entity;
import jakarta.persistence.*;
@Entity
@Table(name = "attendance")
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long studentId, courseId; public java.time.LocalDate attendanceDate; public String status;
}
