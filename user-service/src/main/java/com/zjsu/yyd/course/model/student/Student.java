package com.zjsu.yyd.course.model.student;

import com.zjsu.yyd.course.model.User;
import com.zjsu.yyd.course.model.UserRole;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Entity
@Table(
        name = "student",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "studentId")
        }
)
public class Student extends User {

    @NotBlank(message = "姓名不能为空")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "学号不能为空")
    @Column(nullable = false, unique = true)
    private String studentId;

    @NotBlank(message = "专业不能为空")
    @Column(nullable = false)
    private String major;

    @NotNull(message = "入学年份不能为空")
    @Column(nullable = false)
    private Integer grade;

    public Student() {
        this.setRole(UserRole.STUDENT);
    }

//    // getters & setters
//    public String getStudentId() { return studentId; }
//    public void setStudentId(String studentId) { this.studentId = studentId; }
//
//    public String getMajor() { return major; }
//    public void setMajor(String major) { this.major = major; }
//
//    public Integer getGrade() { return grade; }
//    public void setGrade(Integer grade) { this.grade = grade; }
}
