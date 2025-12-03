package com.zjsu.yyd.course.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Entity
@Table(
        name = "teacher",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "teacherId")
        }
)
public class Teacher extends User {

    @NotBlank(message = "教师工号不能为空")
    @Column(nullable = false, unique = true)
    private String teacherId;

    @NotBlank(message = "姓名不能为空")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "学院不能为空")
    private String department;

    public Teacher() {
        this.setRole(UserRole.TEACHER); // 自动设为教师
    }

//    // getters & setters
//    public String getTeacherId() { return teacherId; }
//    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }
//
//    public String getDepartment() { return department; }
//    public void setDepartment(String department) { this.department = department; }
}
