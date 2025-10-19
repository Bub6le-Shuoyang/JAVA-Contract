package com.example.contract.controller;

import com.example.contract.dto.UpdateRoleRequest;
import com.example.contract.entity.User;
import com.example.contract.service.UserService;
import com.example.contract.service.UserServiceImpl;
import com.example.contract.service.ContractFlowService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Resource
    private UserServiceImpl userServiceImpl;
    private final UserService userService;
    private final ContractFlowService contractFlowService;
    
    public AdminController(UserService userService, ContractFlowService contractFlowService) {
        this.userService = userService;
        this.contractFlowService = contractFlowService;
    }
    @PostMapping("/assign-role")
    public Map<String, Object> assignRole(@RequestParam String username, @RequestParam String role) {
        Map<String, Object> res = new HashMap<>();
        if (userServiceImpl.assignRole(username, role)) {
            res.put("message", "角色分配成功");
        } else {
            res.put("message", "角色分配失败，用户不存在");
        }
        return res;
    }
    @GetMapping("/users")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.findAllUsers();
        return ResponseEntity.ok(users);

    }
    @PostMapping("/update-role")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> updateUserRole(@RequestBody UpdateRoleRequest request) {
        userService.updateUserRole(request.getUsername(), request.getRole());
        return ResponseEntity.ok("User role updated successfully");
    }
    /**
     * [新增] 获取所有会签员（角色为 COUNTERSIGNER）的列表。
     * 这个新接口专门为"提交签注"功能服务，对所有已认证用户开放。
     * 它返回前端期望的 {"success": true, "data": [...]} 格式。
     */
    @GetMapping("/users/countersigners")
    public ResponseEntity<Map<String, Object>> getCountersigners() {
        Map<String, Object> response = new HashMap<>();
        try {
            // 调用新的服务层方法来按角色查找用户
            List<User> users = userService.findUsersByRole("COUNTERSIGNER");
            response.put("success", true);
            response.put("data", users);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取会签员列表时发生服务器内部错误: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 修复数据库中状态不一致的合同
     * 只有管理员可以调用此接口
     */
    @PostMapping("/fix-contract-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> fixContractStatus() {
        Map<String, Object> response = new HashMap<>();
        try {
            contractFlowService.fixInconsistentContractStatus();
            response.put("success", true);
            response.put("message", "合同状态修复完成");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "修复失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
