package com.sms.course.entity;
import jakarta.persistence.*;
@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(unique = true) public String courseCode; public String courseName; public Long departmentId, facultyId; public Integer semester, credits;
}
