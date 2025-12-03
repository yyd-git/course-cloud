package com.zjsu.yyd.course.repository;

import com.zjsu.yyd.course.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    /**
     * 删除某课程所有选课记录
     */
    void deleteAllByCourseId(Long courseId);

    /**
     * 判断学生是否已选某门课
     */
    boolean existsByStudentIdAndCourseId(String studentId, Long courseId);

    /**
     * 获取本课程选课人数
     */
    int countByCourseId(Long courseId);
    /**
     * 获取学生选课次数
     */
    int countByStudentId(String studentId);

    /**
     * 根据学生ID查询其所有选课记录
     */
    List<Enrollment> findByStudentId(String studentId);

    /**
     * 根据课程ID查询所有选课记录
     */
    List<Enrollment> findByCourseId(Long courseId);
}
