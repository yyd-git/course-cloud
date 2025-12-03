package com.zjsu.yyd.course.util;

import com.zjsu.yyd.course.model.User;
import com.zjsu.yyd.course.model.UserRole;
import com.zjsu.yyd.course.model.student.Student;
import com.zjsu.yyd.course.model.student.StudentCreateRequest;
import com.zjsu.yyd.course.model.student.StudentUpdateRequest;

public class StudentMapper {

    /** StudentCreateRequest -> User */
    public static User toUser(StudentCreateRequest req) {
        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPassword(req.getPassword());
        user.setRole(UserRole.STUDENT);
        return user;
    }

    /** StudentCreateRequest -> Student（绑定 User ID） */
    // StudentMapper.java
    public static Student toStudent(StudentCreateRequest req) {
        Student student = new Student();
        // ==== 父类字段 ====
        student.setName(req.getName());
        student.setEmail(req.getEmail());
        student.setPassword(req.getPassword());
        student.setRole(UserRole.STUDENT);
        // ==== 子类字段 ====
        student.setStudentId(req.getStudentId());
        student.setMajor(req.getMajor());
        student.setGrade(req.getGrade());
        return student;
    }


    /** StudentUpdateRequest -> 更新 User */
    public static void updateUser(User user, StudentUpdateRequest req) {
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            user.setPassword(req.getPassword());
        }
    }

    /** StudentUpdateRequest -> 更新 Student */
    public static void updateStudent(Student student, StudentUpdateRequest req) {
        student.setStudentId(req.getStudentId());
        student.setMajor(req.getMajor());
        student.setGrade(req.getGrade());
    }
}
