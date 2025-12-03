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

    // ============================
    // 创建学生
    // ============================
    @Transactional
    public Student createStudent(StudentCreateRequest request) {

        // 校验学号
        if (studentRepository.existsByStudentId(request.getStudentId())) {
            throw new RuntimeException("学号已存在");
        }

        // 校验邮箱
        if (studentRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("邮箱已存在");
        }

        if (!isValidEmail(request.getEmail())) {
            throw new RuntimeException("邮箱格式不合法");
        }

        // 校验 username
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("用户名已存在");
        }

        // 构建 Student
        Student student = StudentMapper.toStudent(request);

        // 保存（会级联写入 user + student）
        return studentRepository.save(student);
    }


    // ============================
    // 查询所有学生
    // ============================
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // ============================
    // 查询学生
    // ============================
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("学生不存在"));
    }

    // ============================
    // 更新学生
    // ============================
    @Transactional
    public Student updateStudent(Long id, StudentUpdateRequest request) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("学生不存在"));

        // 校验学号唯一
        if (request.getStudentId() != null &&
                studentRepository.findByStudentId(request.getStudentId())
                        .filter(s -> !s.getId().equals(id))
                        .isPresent()) {

            throw new RuntimeException("学号已存在");
        }

        // 校验邮箱唯一
        if (request.getEmail() != null &&
                studentRepository.findByEmail(request.getEmail())
                        .filter(s -> !s.getId().equals(id))
                        .isPresent()) {

            throw new RuntimeException("邮箱已存在");
        }

        // 更新字段
        StudentMapper.updateStudent(student, request);
        StudentMapper.updateUser(student, request);

        return studentRepository.save(student);
    }


    // ============================
    // 删除学生
    // ============================
    @Transactional
    public void deleteStudent(Long id) {

        Student student = getStudentById(id);

        // 询问 enrollment-service 是否有选课记录
        ApiResponse<Integer> resp = enrollmentClient.countByStudentId(student.getStudentId());

        if (resp.getCode() != 200) {
            throw new RuntimeException("选课服务异常，无法验证学生是否可删除：" + resp.getMessage());
        }

        Integer count = resp.getData();

        if (count != null && count > 0) {
            throw new RuntimeException("该学生存在选课记录，无法删除");
        }

        // 删除 student（关联 user 一起删）
        studentRepository.delete(student);

        // 若未配置级联，则手动删除 user
        userRepository.deleteById(id);
    }


    // ============================
    // 工具方法
    // ============================
    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    public boolean studentExists(String studentId) {
        return studentRepository.existsByStudentId(studentId);
    }


    // ============================
    // 用户注册
    // ============================
    public User register(String username, String password) {

        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("用户名已被占用");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);

        return userRepository.save(user);
    }


    // ============================
    // 用户登录
    // ============================
    public User login(String username, String password) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("密码错误");
        }

        return user;
    }
}
