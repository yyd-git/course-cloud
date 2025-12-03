package com.zjsu.yyd.course.model;

import lombok.Data;

@Data
public class RegisterRequest {
    private String role; // STUDENT / TEACHER

    private String username;
    private String password;
    private String email;

    // ---------- student fields ----------
    private String studentId;
    private String studentName;
    private String major;
    private Integer grade;

    // ---------- teacher fields ----------
    private String teacherId;
    private String teacherName;
    private String department;
}
