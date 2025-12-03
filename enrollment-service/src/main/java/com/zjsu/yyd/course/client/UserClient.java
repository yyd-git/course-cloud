package com.zjsu.yyd.course.client;

import com.zjsu.yyd.course.model.ApiResponse;
import com.zjsu.yyd.course.model.StudentDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service")
public interface UserClient {

    // 1️⃣ 远程调用：检查学生是否存在
    @CircuitBreaker(name = "userServiceCB", fallbackMethod = "fallbackExistsStudent")
    @GetMapping("/api/user/students/exists/{studentId}")
    ApiResponse<Boolean> existsStudent(@PathVariable("studentId") String studentId);


    // 2️⃣ 远程调用：获取学生信息
    @CircuitBreaker(name = "userServiceCB", fallbackMethod = "fallbackGetStudentById")
    @GetMapping("/api/user/students/{studentId}")
    ApiResponse<StudentDTO> getStudentById(@PathVariable("studentId") String studentId);


    /**
     * fallback 规则：
     *  1. 方法名必须与 fallbackMethod 保持一致
     *  2. 参数必须 = 原参数 + Throwable
     */

    // Fallback: existsStudent
    default ApiResponse<Boolean> fallbackExistsStudent(String studentId, Throwable t) {
        return ApiResponse.error(
                503,
                "User Service 不可用（触发熔断），无法检查学生是否存在：" + studentId +
                        ", reason=" + t.getMessage()
        );
    }

    // Fallback: getStudentById
    default ApiResponse<StudentDTO> fallbackGetStudentById(String studentId, Throwable t) {
        return ApiResponse.error(
                503,
                "User Service 不可用（触发熔断），无法获取学生信息：" + studentId +
                        ", reason=" + t.getMessage()
        );
    }
}
