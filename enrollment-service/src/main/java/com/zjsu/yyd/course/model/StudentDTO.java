package com.zjsu.yyd.course.model;

import lombok.Data;

@Data
public class StudentDTO {
    private String studentId; // 学号
    private String name;
    private String major;
    private Integer grade;
    private String email;
}
