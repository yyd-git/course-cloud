package com.zjsu.yyd.course.model;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private Object user;
}
