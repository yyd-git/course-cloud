package com.zjsu.yyd.course.controller;

import com.zjsu.yyd.course.model.LoginRequest;
import com.zjsu.yyd.course.model.LoginResponse;
import com.zjsu.yyd.course.model.RegisterRequest;
import com.zjsu.yyd.course.model.student.StudentCreateRequest;
import com.zjsu.yyd.course.model.student.StudentUpdateRequest;
import com.zjsu.yyd.course.service.StudentService;
import com.zjsu.yyd.course.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static com.zjsu.yyd.course.common.ApiResponse.success;

@RestController
@RequestMapping("/api/user")
@Tag(name = "用户与学生管理接口", description = "用户系统 + 学生管理接口")
public class UserController {

    private final StudentService studentService;
    private final UserService userService ;

    public UserController(StudentService studentService, UserService userService) {
        this.studentService = studentService;
        this.userService = userService;
    }

    // ================================
    // ======== 学生管理部分 ===========
    // ================================

    @Operation(summary = "新增学生")
    @PostMapping("/students")
    public ResponseEntity<Map<String, Object>> createStudent(
            @Validated @RequestBody StudentCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(success(studentService.createStudent(request)));
    }

    @Operation(summary = "获取所有学生")
    @GetMapping("/students")
    public Map<String, Object> getAllStudents() {
        return success(studentService.getAllStudents());
    }

    @Operation(summary = "根据ID查询学生")
    @GetMapping("/students/{id}")
    public Map<String, Object> getStudentById(@PathVariable Long id) {
        return success(studentService.getStudentById(id));
    }

    @Operation(summary = "更新学生信息")
    @PutMapping("/students/{id}")
    public Map<String, Object> updateStudent(
            @PathVariable Long id,
            @Validated @RequestBody StudentUpdateRequest request
    ) {
        return success(studentService.updateStudent(id, request));
    }

    @Operation(summary = "删除学生")
    @DeleteMapping("/students/{id}")
    public ResponseEntity<Map<String, Object>> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(success(null));
    }

    // ================================
    // ======== 用户相关接口 ============
    // ================================
    // 🚨 注意：这里保留你自己的 User CRUD 或 Token 登录接口。
    // 你只需要把原来的 UserController 方法复制到这里即可。

    @Operation(summary = "检查学生是否存在（提供给其他服务调用）")
    @GetMapping("/students/exists/{studentId}")
    public Map<String, Object> existsStudent(@PathVariable String studentId) {
        boolean exists = studentService.studentExists(studentId);
        return success(exists);
    }

    // ================================
// ======== 用户登录 & 注册接口 ====
// ================================

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody RegisterRequest req) {
        return success(userService.register(req));
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest req) {
        LoginResponse resp = userService.login(req.getUsername(), req.getPassword());
        return success(resp);
    }




}
