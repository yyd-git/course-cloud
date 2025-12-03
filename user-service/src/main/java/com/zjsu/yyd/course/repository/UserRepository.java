package com.zjsu.yyd.course.repository;

import com.zjsu.yyd.course.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // 根据邮箱判断是否存在
    boolean existsByEmail(String email);

    // 根据邮箱查找用户
    Optional<User> findByEmail(String email);


    Optional<User> findByUsername(String username);
}
