package com.zjsu.yyd.course.client;

import com.zjsu.yyd.course.model.ApiResponse;
import com.zjsu.yyd.course.model.StudentDTO;
import org.springframework.stereotype.Component;

@Component
public class UserClientFallback implements UserClient {

    @Override
    public ApiResponse<Boolean> existsStudent(String studentId) {
        return new ApiResponse<>(503, "user-service 不可用", false);
    }

    @Override
    public ApiResponse<StudentDTO> getStudentById(String studentId) {
        return new ApiResponse<>(503, "user-service 不可用", null);
    }
}
