package com.example.contract.repository;

import com.example.contract.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户数据仓库接口
 * Spring Data JPA 会在运行时自动为该接口提供实现。
 * JpaRepository<User, Long> 提供了所有标准的CRUD（创建、读取、更新、删除）操作。
 *
 * @see org.springframework.data.jpa.repository.JpaRepository
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据用户名查找用户。
     * Spring Data JPA 会根据方法名自动生成并执行 SQL 查询。
     * 例如： "SELECT * FROM user WHERE username = ?"
     *
     * @param username 要查找的用户名
     * @return 一个包含用户（如果找到）或为空的 Optional 对象
     */
    Optional<User> findByUsername(String username);

    // 您可以根据需要在这里添加更多自定义的查询方法，例如：
    // Optional<User> findByEmail(String email);
    // List<User> findAllByRole(String role);
}
