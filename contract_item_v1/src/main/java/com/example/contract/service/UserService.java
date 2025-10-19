package com.example.contract.service;

import com.example.contract.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    /**
     * 注册一个新用户。
     */
    boolean register(User user);

    /**
     * 验证用户凭据。
     */
    User authenticate(String username, String rawPassword);

    /**
     * 【修正】更新用户的角色。
     * 方法名和返回类型与 AdminController 和 UserServiceImpl 保持一致。
     *
     * @param username 用户名
     * @param role     新角色
     */
    void updateUserRole(String username, String role);

    /**
     * 【修正】获取所有用户。
     * 确保接口中定义了此方法。
     *
     * @return 所有用户的列表
     */
    List<User> findAllUsers();

    List<User> findUsersByRole(String role);
}
