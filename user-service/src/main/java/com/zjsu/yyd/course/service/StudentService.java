package com.zjsu.yyd.course.service;

import com.zjsu.yyd.course.client.EnrollmentClient;
import com.zjsu.yyd.course.exception.ResourceNotFoundException;
import com.zjsu.yyd.course.model.ApiResponse;
import com.zjsu.yyd.course.model.User;
import com.zjsu.yyd.course.model.student.Student;
import com.zjsu.yyd.course.model.student.StudentCreateRequest;
import com.zjsu.yyd.course.model.student.StudentUpdateRequest;
import com.zjsu.yyd.course.repository.StudentRepository;
import com.zjsu.yyd.course.repository.UserRepository;
import com.zjsu.yyd.course.util.StudentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final EnrollmentClient enrollmentClient;

    public StudentService(StudentRepository studentRepository,
                          UserRepository userRepository,
                          EnrollmentClient enrollmentClient) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.enrollmentClient = enrollmentClient;
    }

    @Transactional
    public Student createStudent(StudentCreateRequest request) {

        // 校验学号和邮箱
        if (studentRepository.existsByStudentId(request.getStudentId())) {
            throw new RuntimeException("学号已存在");
        }
        if (studentRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("邮箱已存在");
        }

        if (!isValidEmail(request.getEmail())) {
            throw new RuntimeException("邮箱格式不合法");
        }

        // 创建 Student（包含父类字段）
        Student student = StudentMapper.toStudent(request);

        // 保存 Student -> 自动插入 users + student 两张表
        return studentRepository.save(student);
    }


    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("学生不存在"));
    }

    @Transactional
    public Student updateStudent(Long id, StudentUpdateRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("学生不存在"));

        // 校验学号和邮箱
        studentRepository.findByStudentId(request.getStudentId())
                .filter(s -> !s.getId().equals(id))
                .ifPresent(s -> { throw new RuntimeException("学号已存在"); });

        studentRepository.findByEmail(request.getEmail())
                .filter(s -> !s.getId().equals(id))
                .ifPresent(s -> { throw new RuntimeException("邮箱已存在"); });

        // 更新字段
        StudentMapper.updateStudent(student, request);  // 子类字段
        StudentMapper.updateUser(student, request);

        return studentRepository.save(student);
    }


    @Transactional
    public void deleteStudent(Long id) {

        Student student = getStudentById(id);

        // 通过 studentId 调 enrollment-service 获取选课数量
        ApiResponse<Integer> resp = enrollmentClient.countByStudentId(student.getStudentId());

        if (resp.getCode() != 200) {
            throw new RuntimeException("选课服务异常，无法验证学生是否可删除：" + resp.getMessage());
        }

        Integer count = resp.getData();

        if (count != null && count > 0) {
            throw new RuntimeException("该学生存在选课记录，无法删除");
        }

        // 允许删除
        studentRepository.delete(student);
        userRepository.deleteById(id);
    }



    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    public boolean studentExists(String studentId) {
        return studentRepository.existsByStudentId(studentId);
    }
}
