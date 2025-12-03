package com.zjsu.yyd.course.client;

import com.zjsu.yyd.course.model.ApiResponse;
import com.zjsu.yyd.course.service.EnrollmentService.CourseInfo;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "catalog-service")
public interface CatalogClient {

    @CircuitBreaker(name = "catalogServiceCB", fallbackMethod = "fallbackGetCourseById")
    @GetMapping("/api/courses/{courseId}")
    ApiResponse<CourseInfo> getCourseById(@PathVariable("courseId") Long courseId);

    /**
     * fallback 必须是 default 方法
     * 且参数列表需为：原参数 + Throwable
     */
    default ApiResponse<CourseInfo> fallbackGetCourseById(Long courseId, Throwable t) {
        return ApiResponse.error(
                503,
                "Catalog Service 不可用（触发熔断），courseId=" + courseId + ", reason=" + t.getMessage()
        );
    }
}
