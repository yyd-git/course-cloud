package com.zjsu.yyd.course.model.student;

import lombok.Data;

/**
 * 用于更新学生信息（password 为可选，只有在用户填写新密码时才更新）
 */
@Data
public class StudentUpdateRequest {
    private String studentId;
    private String name;
    private String major;
    private Integer grade;
    private String email;

    // 可选：当用户想修改密码时提供
    private String password;
}
