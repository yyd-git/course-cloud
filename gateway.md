# 📘 CourseHub 微服务系统

CourseHub 是一个基于 **Spring Cloud 微服务架构** 构建的课程管理平台，包含用户管理、课程管理、JWT 鉴权、网关路由等核心功能。

项目采用：
* Spring Boot
* Spring Cloud Gateway
* Spring WebFlux
* MySQL + Spring Data JPA
* JWT（jjwt）
* Lombok

适合作为 **课程设计 / 毕设 / 微服务入门项目**。

---

## 🏛 项目结构

coursehub/ │ ├── gateway-service # API 网关：路由、鉴权、白名单处理 │ ├── filter/JwtAuthenticationFilter.java │ └── util/JwtUtil.java │ ├── user-service # 用户服务：学生/教师登录注册、JWT生成 │ ├── controller │ ├── service │ ├── entity │ └── util/JwtUtil.java │ ├── course-service # 课程管理微服务（示例，可拓展） │ └── README.md


---

## 🚀 功能概览

### 🔐 用户服务（User Service）
* 学生注册、登录
* 教师注册、登录
* 生成携带 `username` & `role` 的 JWT
* 用户信息管理

### 🌐 网关服务（Gateway Service）
* 拦截所有请求
* 登录 / 注册自动放行
* 校验 JWT
* 将用户信息透传给下游服务：
    * `X-USER: username`
    * `X-ROLE: role`

---

## 🔑 JWT 设计说明

### Token 字段：
* **sub**：用户名
* **role**：用户角色（STUDENT / TEACHER）
* **iat**：签发时间
* **exp**：过期时间（24 小时）

### Header 示例

```bash
Authorization: Bearer <token>
Token Payload 示例
JSON

{
  "sub": "alice",
  "role": "STUDENT",
  "iat": 1710000000,
  "exp": 1710600000
}
🧱 核心代码片段
user-service（生成 Token）
Java

public static String generateToken(String username, String role) {
    return Jwts.builder()
            .setSubject(username)
            .claim("role", role)
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
            .signWith(KEY)
            .compact();
}
gateway-service（解析 Token + 校验）
Java

public boolean validateToken(String token) {
    try {
        parseToken(token);
        return true;
    } catch (JwtException e) {
        return false;
    }
}
📥 登录请求示例
学生登录
Bash

POST /api/students/login
JSON

{
  "username": "student001",
  "password": "123456"
}
📤 登录成功示例
JSON

{
  "token": "xxxxx.yyyyy.zzzzz",
  "role": "STUDENT",
  "username": "student001"
}
🔗 鉴权后的接口访问
例如调用课程服务：

SQL

GET /api/courses/list
Authorization: Bearer xxxxx.yyyyy.zzzzz
网关自动注入：

Makefile

X-USER: student001
X-ROLE: STUDENT
🛠 本地运行步骤
1. 创建数据库
SQL

CREATE DATABASE coursehub CHARACTER SET utf8mb4;
2. 修改 user-service 的 application.yml
YAML

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/coursehub?useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: 123456
3. 启动服务
依次启动：

Bash

mvn spring-boot:run -pl user-service
mvn spring-boot:run -pl gateway-service
🧪 测试流程（Postman）
调用登录接口获取 Token

在受保护接口加入 Header：

Makefile

Authorization: Bearer <token>