package com.zjsu.yyd.course.repository;

import com.zjsu.yyd.course.model.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    boolean existsByTeacherId(String teacherId);
}
