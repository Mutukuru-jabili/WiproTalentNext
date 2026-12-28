package com.sms.course.entity;
import jakarta.persistence.*;
@Entity
@Table(name = "departments")
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(unique = true) public String departmentCode; public String departmentName;
}
