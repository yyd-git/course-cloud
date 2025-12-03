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
        user.setUsername(req.getUsername());  // ✅ 使用 username
        user.setEmail(req.getEmail());
        user.setPassword(req.getPassword());
        user.setRole(UserRole.STUDENT);
        return user;
    }

    /** StudentCreateRequest -> Student（包含父类字段） */
    public static Student toStudent(StudentCreateRequest req) {
        Student student = new Student();

        // ==== 父类 User 字段 ====
        student.setUsername(req.getUsername());  // ✅ 使用 username
        student.setEmail(req.getEmail());
        student.setPassword(req.getPassword());
        student.setRole(UserRole.STUDENT);

        // ==== Student 自己的字段 ====
        student.setName(req.getName());
        student.setStudentId(req.getStudentId());
        student.setMajor(req.getMajor());
        student.setGrade(req.getGrade());

        return student;
    }

    /** 更新 User 信息（父类） */
    public static void updateUser(User user, StudentUpdateRequest req) {
        user.setEmail(req.getEmail());

        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            user.setPassword(req.getPassword());
        }
    }

    /** 更新 Student 信息（子类） */
    public static void updateStudent(Student student, StudentUpdateRequest req) {
        student.setName(req.getName());
        student.setStudentId(req.getStudentId());
        student.setMajor(req.getMajor());
        student.setGrade(req.getGrade());
    }
}
