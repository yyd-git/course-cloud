package com.zjsu.yyd.course.client;

import com.zjsu.yyd.course.model.ApiResponse;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class EnrollmentClientFallback implements EnrollmentClient {

    @Override
    public ApiResponse<Integer> countByStudentId(String studentId) {
        return ApiResponse.error(
                503,
                "Enrollment Service 不可用，无法检查学生选课数：" + studentId
        );
    }


}

