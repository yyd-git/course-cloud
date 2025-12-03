//package com.zjsu.yyd.course.controller;
//
//import com.zjsu.yyd.course.model.student.Student;
//import com.zjsu.yyd.course.model.student.StudentCreateRequest;
//import com.zjsu.yyd.course.model.student.StudentUpdateRequest;
//import com.zjsu.yyd.course.service.StudentService;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.Parameter;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.validation.annotation.Validated;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Map;
//
//import static com.zjsu.yyd.course.common.ApiResponse.success;
//
//@RestController
//@RequestMapping("/api/students")
//@Tag(name = "学生管理接口", description = "学生的增删改查接口")
//public class StudentController {
//
//    private final StudentService studentService;
//
//    public StudentController(StudentService studentService) {
//        this.studentService = studentService;
//    }
//
//    @Operation(summary = "新增学生")
//    @PostMapping
//    public ResponseEntity<Map<String, Object>> createStudent(
//            @Validated @RequestBody StudentCreateRequest request
//    ) {
//        return ResponseEntity.status(HttpStatus.CREATED)
//                .body(success(studentService.createStudent(request)));
//    }
//
//    @Operation(summary = "获取所有学生")
//    @GetMapping
//    public Map<String, Object> getAllStudents() {
//        return success(studentService.getAllStudents());
//    }
//
//    @Operation(summary = "根据ID查询学生")
//    @GetMapping("/{id}")
//    public Map<String, Object> getStudentById(@PathVariable Long id) {
//        return success(studentService.getStudentById(id));
//    }
//
//    @Operation(summary = "更新学生信息")
//    @PutMapping("/{id}")
//    public Map<String, Object> updateStudent(
//            @PathVariable Long id,
//            @Validated @RequestBody StudentUpdateRequest request
//    ) {
//        return success(studentService.updateStudent(id, request));
//    }
//
//    @Operation(summary = "删除学生")
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Map<String, Object>> deleteStudent(@PathVariable Long id) {
//        studentService.deleteStudent(id);
//        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(success(null));
//    }
//}
