package com.zjsu.yyd.course.client;

import com.zjsu.yyd.course.model.ApiResponse;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class EnrollmentClientFallback implements EnrollmentClient {

    @Override
    public void deleteEnrollmentsByCourse(Long courseId) {
        System.err.println("Enrollment service unavailable, skip delete.");
    }

    @Override
    public Map<String, Object> getEnrollmentCount(Long courseId) {
        System.err.println("Enrollment service unavailable, return default count.");

        Map<String, Object> fallback = new HashMap<>();
        fallback.put("data", 0); // 默认返回0
        return fallback;
    }

    @Override
    public ApiResponse<Integer> countByCourseId(Long courseId) {
        return ApiResponse.error(503, "enrollment-service unavailable");
    }

}

