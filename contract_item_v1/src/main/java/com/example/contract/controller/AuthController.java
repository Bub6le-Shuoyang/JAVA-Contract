package com.example.contract.controller;

import com.example.contract.entity.User;
import com.example.contract.security.JwtUtils;
import com.example.contract.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Resource
    private UserService userService;

    @Resource
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        Map<String, Object> res = new HashMap<>();
        User user = userService.authenticate(username, password);
        if (user == null) {
            res.put("message", "用户名或密码错误");
            return res;
        }
        String token = jwtUtils.generateToken(user.getUsername(), user.getRole());
        res.put("token", token);
        res.put("role", user.getRole());
        return res;
    }
    @PostMapping("/register")

    public Map<String, Object> register(@RequestBody User newUser) {
        Map<String, Object> res = new HashMap<>();

        // 调用 UserService 中你已经写好的 register 方法
        boolean isSuccess = userService.register(newUser);

        if (isSuccess) {
            res.put("message", "注册成功");
        } else {
            // 根据你的 Service 逻辑，失败的原因可能是用户名已存在或密码格式不正确
            res.put("message", "注册失败，用户名可能已存在或密码格式不符合要求（至少6位，包含大写字母和数字）");
        }

        return res;
    }
}
