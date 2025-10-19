package com.example.contract.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.contract.entity.User;
import com.example.contract.mapper.UserMapper;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * [补全] 同时实现 UserService 和 UserDetailsService 接口.
 * UserDetailsService 是 Spring Security 进行用户认证和授权的关键集成点.
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService, UserDetailsService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();


    public User findByUsername(String username) {
        // 使用 MyBatis-Plus 的 baseMapper 进行查询
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public boolean register(User user) {
        User existUser = this.findByUsername(user.getUsername());
        if (existUser != null) {
            return false; // 用户已存在
        }
        // 密码复杂度校验
        if (user.getPassword() == null || !user.getPassword().matches("^(?=.*[A-Z])(?=.*\\d).{6,}$")) {
            return false;
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER"); // 默认角色应为普通用户
        return this.save(user); // 使用 ServiceImpl 的 save 方法，更简洁
    }

    @Override
    public User authenticate(String username, String rawPassword) {
        User user = this.findByUsername(username);
        if (user != null && passwordEncoder.matches(rawPassword, user.getPassword())) {
            return user;
        }
        return null;
    }

    @Override
    public void updateUserRole(String username, String role) {
        User user = this.findByUsername(username);
        if (user != null) {
            user.setRole(role);
            this.updateById(user); // 使用 ServiceImpl 的 updateById 方法进行更新
        } else {
            throw new RuntimeException("尝试为一个不存在的用户更新角色: " + username);
        }
    }

    @Override
    public List<User> findAllUsers() {
        return this.list(); // 使用 ServiceImpl 的 list 方法获取所有用户
    }

    /**
     * [核心修复] 实现 UserDetailsService 接口的 loadUserByUsername 方法.
     * 该方法在用户登录或携带Token访问受保护资源时被 Spring Security 调用，
     * 用于从数据源加载用户核心信息（用户名、密码、权限）.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = this.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 确保角色有ROLE_前缀
        String role = user.getRole().startsWith("ROLE_") ? user.getRole() : "ROLE_" + user.getRole();

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority(role))
        );
    }

    /**
     * 为指定用户创建权限集合，这是解决管理员权限问题的关键。
     * Spring Security 的 hasRole("ADMIN") 方法会检查用户是否拥有名为 "ROLE_ADMIN" 的权限。
     * @param user 用户实体对象
     * @return 包含正确格式权限的集合
     */
    private Collection<? extends GrantedAuthority> getAuthorities(User user) {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole()));
    }
    public boolean assignRole(String username, String role) {
        this.updateUserRole(username, role);
        return true;
    }
    @Override
    public List<User> findUsersByRole(String role) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role", role);
        return baseMapper.selectList(queryWrapper);
    }
}
