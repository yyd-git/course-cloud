package com.zjsu.yyd.course.client;

import com.zjsu.yyd.course.model.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(
        name = "enrollment-service",
        fallback = EnrollmentClientFallback.class
)
public interface EnrollmentClient {

    @DeleteMapping("/api/enrollments/course/{courseId}")
    void deleteEnrollmentsByCourse(@PathVariable("courseId") Long courseId);

    @GetMapping("/api/enrollments/course/{courseId}/count")
    Map<String, Object> getEnrollmentCount(@PathVariable("courseId") Long courseId);



    @GetMapping("/api/enrollments/course/{courseId}/count")
    ApiResponse<Integer> countByCourseId(@PathVariable Long courseId);




}
