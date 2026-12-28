package com.sms.result.entity;
import jakarta.persistence.*;
@Entity
@Table(name = "results")
public class Result {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long studentId, courseId; public Integer semester, internalMarks, externalMarks, totalMarks; public String grade, resultStatus;
}
