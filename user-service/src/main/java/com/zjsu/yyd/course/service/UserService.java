package com.zjsu.yyd.course.service;

import com.zjsu.yyd.course.exception.ResourceNotFoundException;
import com.zjsu.yyd.course.model.*;
import com.zjsu.yyd.course.model.student.Student;
import com.zjsu.yyd.course.repository.StudentRepository;
import com.zjsu.yyd.course.repository.TeacherRepository;
import com.zjsu.yyd.course.repository.UserRepository;
import com.zjsu.yyd.course.util.JwtUtil;
import com.zjsu.yyd.course.util.StudentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final JwtUtil jwtUtil;  // 注入 JwtUtil

    public UserService(UserRepository userRepository,
                       StudentRepository studentRepository,
                       TeacherRepository teacherRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.jwtUtil = jwtUtil;
    }

    // =============================
    // 用户注册 (支持 student + teacher)
    // =============================
    @Transactional
    public User register(RegisterRequest req) {

        // 校验 username
        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            throw new RuntimeException("用户名已存在");
        }

        // 校验 email
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("邮箱已存在");
        }

        // 根据角色注册
        if ("STUDENT".equalsIgnoreCase(req.getRole())) {
            return createStudent(req);
        }

        if ("TEACHER".equalsIgnoreCase(req.getRole())) {
            return createTeacher(req);
        }

        throw new RuntimeException("无效的角色类型：" + req.getRole());
    }

    // =============================
    // 登录
    // =============================
    public LoginResponse login(String username, String password) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("密码错误");
        }

//        // 生成 Token
//        String token = JwtUtil.generateToken(user.getUsername(), user.getRole().name());
        // ✅ 调用实例方法生成 Token
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        LoginResponse resp = new LoginResponse();
        resp.setToken(token);
        resp.setUser(user);

        return resp;
    }

    // =============================
    // 内部：创建学生
    // =============================
    private Student createStudent(RegisterRequest req) {

        if (studentRepository.existsByStudentId(req.getStudentId())) {
            throw new RuntimeException("学号已存在");
        }

        Student stu = new Student();
        stu.setUsername(req.getUsername());
        stu.setPassword(req.getPassword());
        stu.setEmail(req.getEmail());

        stu.setStudentId(req.getStudentId());
        stu.setName(req.getStudentName());
        stu.setMajor(req.getMajor());
        stu.setGrade(req.getGrade());

        return studentRepository.save(stu);
    }

    // =============================
    // 内部：创建教师
    // =============================
    private Teacher createTeacher(RegisterRequest req) {

        if (teacherRepository.existsByTeacherId(req.getTeacherId())) {
            throw new RuntimeException("教师工号已存在");
        }

        Teacher t = new Teacher();
        t.setUsername(req.getUsername());
        t.setPassword(req.getPassword());
        t.setEmail(req.getEmail());

        t.setTeacherId(req.getTeacherId());
        t.setName(req.getTeacherName());
        t.setDepartment(req.getDepartment());

        return teacherRepository.save(t);
    }
}
