package com.sms.course.entity;
import jakarta.persistence.*;
@Entity
@Table(name = "enrollments")
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long studentId, courseId; public java.time.LocalDate enrollmentDate;
}
