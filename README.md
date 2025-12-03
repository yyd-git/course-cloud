# 🎓 校园选课系统（Course Management System）

## 一、项目说明

CourseHub 是一个基于 Spring Cloud 微服务架构 构建的校园选课系统，支持学生登录、课程管理、学生选课、JWT 鉴权、服务注册发现等功能。

项目已完整拆分为多个独立服务，支持 Docker Compose 一键部署

### 项目模块：

- **课程管理（catalog-service）**：支持增删改查课程信息；
- **用户管理（user-service）**：支持注册、修改、删除学生信息；
- **选课管理（Enrollment-service）**：支持学生选课、退课及课程选课查询；
- **全局网关（gateway-service）**：让所有接口通过网关，统一管理和设置token；
- **全局异常处理**：统一返回错误信息，符合 REST 规范；
- **数据存储**：mysql数据库；
- **接口测试**：支持 Swagger UI 与 Apifox 导入测试。

---

## ️ 二、如何运行项目

### 📍 环境要求

| 项目        | 版本                         |
| ----------- | ---------------------------- |
| JDK         | 17 或以上                    |
| Maven       | 3.8+                         |
| Spring Boot | 3.5.6                        |
| IDE         | IntelliJ IDEA / Eclipse 均可 |

---

### 启动步骤（本地）

1. **克隆或导入项目**

   ```bash
   git clone https://github.com/yourname/course.git
   ```
2. **导入到 IntelliJ IDEA / Eclipse**
3. **运行主类**

   ```java
   com.zjsu.<你的姓名拼音缩写>.course.CourseApplication
   ```
4. **访问系统接口文档**

   ```
   http://localhost:8081/swagger-ui/index.html
   http://localhost:8082/swagger-ui/index.html
   http://localhost:8083/swagger-ui/index.html
   nacos：http://localhost:8080/
   ```

---


### 启动步骤（部署）
1. **构建镜像**
项目根目录执行：

   ```
   docker compose build 
   ```
2. **启动所有服务**

   ```
   docker compose up -d
   ```
  

3. **查看容器状态**

   ```
   docker compose ps
   ```


4. **查看输出**

   ```
   docker logs catalog-service
   ```
  
---


## 三、API 接口列表

### 🎓 用户服务（user-service）

| 方法   | 路径                   | 功能                             |
| ------ | ---------------------- | -------------------------------- |
| POST   | `/api/user/students`      | 创建学生                         |
| GET    | `/api/user/students`      | 查询所有学生                     |
| GET    | `/api/user/students/{id}` | 按 ID 查询学生                   |
| PUT    | `/api/user/students/{id}` | 修改学生信息                     |
| DELETE | `/api/user/students/{id}` | 删除学生（若存在选课则禁止删除） |
| POST   | `/api/user/register`      | 用户注册                       |
| POST   | `/api/user/login`         | 登录并返回 JWT |
---

### 课程管理（CourseController）

| 方法   | 路径                  | 功能         |
| ------ | --------------------- | ------------ |
| POST   | `/api/courses`      | 创建课程     |
| GET    | `/api/courses`      | 查询所有课程 |
| GET    | `/api/courses/{id}` | 查询单门课程 |
| PUT    | `/api/courses/{id}` | 修改课程     |
| DELETE | `/api/courses/{id}` | 删除课程     |

---

### 选课管理（EnrollmentController）

| 方法   | 路径                                                | 功能               |
| ------ | --------------------------------------------------- | ------------------ |
| POST   | `/api/enrollments?studentId={sid}&courseId={cid}` | 学生选课           |
| GET    | `/api/enrollments`                                | 查询所有选课记录   |
| GET    | `/api/enrollments/student/{studentId}`            | 查询某学生选课记录 |
| GET    | `/api/enrollments/course/{courseId}`              | 查询课程对应学生   |
| DELETE | `/api/enrollments/{enrollmentId}`                 | 退课               |

---

## 四、测试说明

### 测试工具

- Swagger UI（内置接口调试）
- Apifox（导入 Swagger 文档自动生成接口）
- Postman（可选）

---

### 常规测试用例

#### 1⃣ 创建学生

```json
POST /api/students
{
  "studentId": "S2024001",
  "name": "张三",
  "major": "计算机科学",
  "grade": 2021,
  "email": "zhangsan@example.com"
}
```

**预期结果：**
返回 201 状态码 + 学生对象 JSON。

---

#### 2⃣ 创建学生时邮箱格式错误

```json
POST /api/students
{
  "studentId": "S2024002",
  "name": "李四",
  "major": "软件工程",
  "grade": 2022,
  "email": "lisi@wrong"
}
```

**预期结果：**

```json
{
  "code": 400,
  "message": "Invalid email format"
}
```

---

#### 3️ 学生存在选课时删除

```bash
DELETE /api/students/S2024001
```

**预期结果：**

```json
{
  "code": 400,
  "message": "Student cannot be deleted because there are course selections"
}
```

---

#### 4️ 查询课程列表

```bash
GET /api/courses
```

**预期结果：**
返回课程数组列表 JSON。

---

#### 5⃣ 学生选课与退课

```bash
POST /api/enrollments?studentId=S2024001&courseId=C1001
DELETE /api/enrollments/{enrollmentId}
```

**预期结果：**
选课成功返回 201，退课成功返回 204。

---

### 状态码规范

| 状态码 | 含义                   |
| ------ | ---------------------- |
| 200    | 查询成功               |
| 201    | 创建成功               |
| 204    | 删除成功（无返回内容） |
| 400    | 参数错误 / 业务错误    |
| 404    | 资源不存在             |

---



## 五、总结

- 系统实现了课程、学生与选课的完整 CRUD 流程；
- 使用统一异常处理，保证接口返回一致；
- 所有接口通过 Swagger 调试验证；
- 可进一步扩展数据库持久化与权限模块。

## 六、Docker 部署

#### 1、构建镜像

- 项目目录下有 Dockerfile，可执行以下命令：
- docker compose build

#### 2、启动服务

- docker compose up -d

#### 3、查看容器状态

- docker compose ps


#### 3、服务部署
- 部署compose

```
services:
  nacos:
    image: nacos/nacos-server:v2.3.2
    container_name: nacos
    environment:
      MODE: standalone
      PREFER_HOST_MODE: hostname
      NACOS_AUTH_ENABLE: "false"
    ports:
      - "8848:8848"
      - "9848:9848"
    volumes:
      - ./nacos-data:/home/nacos/data
    networks:
      - coursehub-network
    restart: always
    # 可以保留简单健康检查，但 Compose 里不要依赖它
    healthcheck:
      test: ["CMD-SHELL", "curl -f http://localhost:8848/nacos/v1/ns/operator/servers || exit 0"]
      interval: 10s
      timeout: 5s
      retries: 3
      start_period: 20s

  mysql:
    image: mysql:8
    container_name: coursehub-mysql
    restart: always
    environment:
      MYSQL_ROOT_PASSWORD: 00000712
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./mysql-init:/docker-entrypoint-initdb.d
    networks:
      - coursehub-network
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 5s
      timeout: 5s
      retries: 10
      start_period: 10s

  catalog-service:
    build:
      context: ./catalog-service
    container_name: catalog-service
    ports:
      - "8082:8082"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_CLOUD_NACOS_DISCOVERY_SERVER_ADDR: nacos:8848
    depends_on:
      mysql:
        condition: service_healthy
      nacos:
        condition: service_started
    networks:
      - coursehub-network

  enrollment-service:
    build:
      context: ./enrollment-service
    container_name: enrollment-service
    ports:
      - "8083:8083"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_CLOUD_NACOS_DISCOVERY_SERVER_ADDR: nacos:8848
    depends_on:
      mysql:
        condition: service_healthy
      nacos:
        condition: service_started
      catalog-service:
        condition: service_started
    networks:
      - coursehub-network

  user-service:
    build:
      context: ./user-service
    container_name: user-service
    ports:
      - "8081:8081"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_CLOUD_NACOS_DISCOVERY_SERVER_ADDR: nacos:8848
    depends_on:
      mysql:
        condition: service_healthy
      nacos:
        condition: service_started
      catalog-service:
        condition: service_started
    networks:
      - coursehub-network

  # ===========================
  #  Gateway Service（新增）
  # ===========================
  gateway-service:
    build:
      context: ./gateway-service        # 你的 gateway 目录名
    container_name: gateway-service
    ports:
      - "8090:8090"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_CLOUD_NACOS_DISCOVERY_SERVER_ADDR: nacos:8848
    depends_on:
      nacos:
        condition: service_started
      user-service:
        condition: service_started
      catalog-service:
        condition: service_started
      enrollment-service:
        condition: service_started
    networks:
      - coursehub-network

networks:
  coursehub-network:
    driver: bridge

volumes:
  mysql_data:



```
  
## 七、测试

#### 1、查看nacos注册（上一次实验）
```
#!/bin/bash
set -e

echo "===== 启动所有服务 ====="
docker compose up -d

echo "===== 等待服务启动（30秒） ====="
sleep 30

echo "===== 检查 Nacos 控制台访问 ====="
curl -I http://localhost:8848/nacos/

echo ""
echo "===== 检查 catalog-service 是否注册到 Nacos ====="
curl -s "http://localhost:8848/nacos/v1/ns/instance/list?serviceName=catalog-service&groupName=DEFAULT_GROUP"

echo ""
echo "===== 检查 enrollment-service 是否注册到 Nacos ====="
curl -s "http://localhost:8848/nacos/v1/ns/instance/list?serviceName=enrollment-service&groupName=DEFAULT_GROUP"

echo ""
echo "===== 循环测试 enrollment-service 接口 ====="
for i in {1..10}; do
  echo "第 $i 次请求:"
  curl -s -X GET "http://localhost:8082/api/enrollments"
  echo ""
done

echo ""
echo "===== 查看容器状态 ====="
docker compose ps

```

输出:
![1764121739180](image/README/1764121739180.png)
![1764121745763](image/README/1764121745763.png)
![1764121754606](image/README/1764121754606.png)

#### 2、不通过网关调用接口，查看接口可用性（swagger文档）
![alt text](image.png)
![alt text](image-1.png)
![alt text](image-2.png)
![alt text](image-3.png)

#### 3、通过网关实验登录接口
```
#!/bin/bash

echo "======================================"
echo "1. 尝试在没有 Token 的情况下访问学生列表（应失败）"
echo "======================================"

curl -i -X GET "http://localhost:8090/api/user/students"
echo -e "\n\n"


echo "======================================"
echo "2. 登录获取 JWT Token"
echo "======================================"

LOGIN_RESPONSE=$(curl -s -X POST "http://localhost:8081/api/user/login" \
  -H "Content-Type: application/json" \
  -d '{
        "username": "yyd",
        "password": "123456"
      }')

echo "登录返回：$LOGIN_RESPONSE"
echo


# 正确从 data.token 获取
TOKEN=$(echo "$LOGIN_RESPONSE" | jq -r '.data.token')

if [ "$TOKEN" = "null" ] || [ -z "$TOKEN" ]; then
    echo "❌ 未能正确获取 token，请检查登录接口！"
    exit 1
fi

echo "成功获取 Token：$TOKEN"
echo


echo "======================================"
echo "3. 使用 Token 再次访问学生列表（应成功）"
echo "======================================"

curl -i -X GET "http://localhost:8090/api/user/students" \
  -H "Authorization: Bearer $TOKEN"

echo -e "\n\n"

```

返回：
![alt text](image-4.png)
![alt text](image-5.png)