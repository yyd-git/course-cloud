package com.zjsu.yyd.course.service;

import com.zjsu.yyd.course.client.CatalogClient;
import com.zjsu.yyd.course.client.UserClient;
import com.zjsu.yyd.course.exception.ResourceNotFoundException;
import com.zjsu.yyd.course.model.ApiResponse;
import com.zjsu.yyd.course.model.Enrollment;
import com.zjsu.yyd.course.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepo;
    private final UserClient userClient;          // ✅ 用 Feign 查询学生
    private final CatalogClient catalogClient;    // 课程微服务 Feign

    public EnrollmentService(EnrollmentRepository enrollmentRepo,
                             UserClient userClient,
                             CatalogClient catalogClient) {
        this.enrollmentRepo = enrollmentRepo;
        this.userClient = userClient;
        this.catalogClient = catalogClient;
    }

    /**
     * 选课逻辑：使用 studentId（学号）＋ courseId
     */
    @Transactional
    public Enrollment enrollStudent(String studentId, Long courseId) {

        // 1️⃣ 通过 user-service 判断学生是否存在
        if (!studentExists(studentId)) {
            throw new ResourceNotFoundException("学生不存在：" + studentId);
        }

        // 2️⃣ 获取课程信息（Feign 调用 catalog-service）
        CourseInfo course = getCourseInfo(courseId);

        // 3️⃣ 判断是否重复选课
        if (enrollmentRepo.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new RuntimeException("该学生已选择此课程");
        }

        // 4️⃣ 容量检查
        long enrolledCount = enrollmentRepo.countByCourseId(courseId);
        if (enrolledCount >= course.getCapacity()) {
            throw new RuntimeException("课程人数已满");
        }

        // 5️⃣ 保存选课记录
        Enrollment enrollment = new Enrollment(studentId, courseId);
        return enrollmentRepo.save(enrollment);
    }

    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepo.findAll();
    }

    public List<Enrollment> getEnrollmentsByStudent(String studentId) {
        return enrollmentRepo.findByStudentId(studentId);
    }

    public List<Enrollment> getEnrollmentsByCourse(Long courseId) {
        return enrollmentRepo.findByCourseId(courseId);
    }

    @Transactional
    public void deleteEnrollment(Long id) {
        if (!enrollmentRepo.existsById(id)) {
            throw new RuntimeException("选课记录不存在");
        }
        enrollmentRepo.deleteById(id);
    }

    /**
     * ✔ studentId -> 跨服务查询 user-service
     */
    private boolean studentExists(String studentId) {
        try {
            ApiResponse<Boolean> resp = userClient.existsStudent(studentId);
            return resp != null && resp.getCode() == 200 && Boolean.TRUE.equals(resp.getData());
        } catch (Exception e) {
            throw new ResourceNotFoundException("无法访问 user-service，学生验证失败");
        }
    }

    /**
     * ✔ 使用 Feign 获取课程信息
     */
    private CourseInfo getCourseInfo(Long courseId) {

        ApiResponse<CourseInfo> resp = catalogClient.getCourseById(courseId);

        if (resp == null) {
            throw new ResourceNotFoundException("无法查询课程信息（catalog-service 不可用）");
        }

        if (resp.getCode() != 200 || resp.getData() == null) {
            throw new ResourceNotFoundException("课程不存在：" + courseId);
        }

        return resp.getData();
    }

    public int countByCourseId(Long courseId) {
        return enrollmentRepo.countByCourseId(courseId);
    }
    public int countByStudentId(String studentId) {
        return enrollmentRepo.countByStudentId(studentId);
    }

    @Transactional
    public void deleteByCourse(Long courseId) {
        List<Enrollment> enrollments = getEnrollmentsByCourse(courseId);
        enrollmentRepo.deleteAll(enrollments);
    }

    /** DTO：课程信息 */
    public static class CourseInfo {
        private Long id;
        private String title;
        private int capacity;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public int getCapacity() { return capacity; }
        public void setCapacity(int capacity) { this.capacity = capacity; }
    }
}
