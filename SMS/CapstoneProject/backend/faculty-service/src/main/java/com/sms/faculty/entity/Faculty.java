package com.sms.faculty.entity;
import jakarta.persistence.*;
@Entity
@Table(name = "faculty")
public class Faculty {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long userId, departmentId; public String name, email, facultyCode, designation;
}
