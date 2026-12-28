package com.sms.student.entity;
import jakarta.persistence.*;
@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(unique = true, nullable = false)
    public Long userId;
    @Column(unique = true)
    public String rollNumber;
    public String name, email, phone, gender, address;
    public Long departmentId;
    public Integer semester;
}
