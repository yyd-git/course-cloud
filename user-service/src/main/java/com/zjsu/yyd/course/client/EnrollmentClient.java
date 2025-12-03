package com.zjsu.yyd.course.client;

import com.zjsu.yyd.course.model.ApiResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
@FeignClient(
        name = "enrollment-service",
        fallback = EnrollmentClientFallback.class
)

public interface EnrollmentClient {

    @GetMapping("/api/enrollments/student/{studentId}/count")
    ApiResponse<Integer> countByStudentId(@PathVariable("studentId") String studentId);

}
