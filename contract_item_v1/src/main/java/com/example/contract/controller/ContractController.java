package com.example.contract.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.contract.dto.SigningRequest;
import com.example.contract.dto.SignedContractDTO;
import com.example.contract.entity.Contract;
import com.example.contract.mapper.UserMapper;
import com.example.contract.service.ContractService;
import com.example.contract.service.ContractFlowService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/contract")
public class ContractController {

    @Resource
    private ContractService contractService;

    @Resource  // 添加UserMapper依赖
    private UserMapper userMapper;

    @Resource
    private ContractFlowService contractFlowService;

    @PostMapping("/create")
    public Map<String, Object> create(@RequestPart("contract") Contract contract,
                                      @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {
        Map<String, Object> res = new HashMap<>();
        if (contractService.createContract(contract, file)) {
            res.put("message", "合同创建成功");
            res.put("success", true);
        } else {
            res.put("message", "合同创建失败");
            res.put("success", false);
        }
        return res;
    }

    @GetMapping("/list")
    public Map<String, Object> listContracts() {
        Map<String, Object> res = new HashMap<>();
        List<Contract> contracts = contractService.getAllContracts();
        res.put("data", contracts);
        res.put("success", true);
        return res;
    }

    @PostMapping("/update")
    public Map<String, Object> updateContract(@RequestPart("contract") Contract contract,
                                              @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {
        Map<String, Object> res = new HashMap<>();
        if (contractService.updateContract(contract, file)) {
            res.put("success", true);
            res.put("message", "合同更新成功");
        } else {
            res.put("success", false);
            res.put("message", "合同更新失败");
        }
        return res;
    }

    @DeleteMapping("/delete")
    public Map<String, Object> deleteContract(@RequestParam Long id) {
        Map<String, Object> res = new HashMap<>();
        if (contractService.deleteContract(id)) {
            res.put("success", true);
            res.put("message", "合同删除成功");
        } else {
            res.put("success", false);
            res.put("message", "合同删除失败");
        }
        return res;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getContractById(@PathVariable Long id) {
        Map<String, Object> res = new HashMap<>();
        // 注意：这里我们假设 ContractService 中有一个 getContractById 方法
        Contract contract = contractService.getContractById(id);
        if (contract != null) {
            res.put("data", contract);
            res.put("success", true);
        } else {
            res.put("message", "合同未找到");
            res.put("success", false);
        }
        return res;
    }
    @PostMapping("/submit-for-review")
    public ResponseEntity<Map<String, Object>> submitForReview(@RequestBody SigningRequest signingRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 验证用户是否存在 - 使用正确的User实体类
            QueryWrapper<com.example.contract.entity.User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("username", signingRequest.getOperator());
            com.example.contract.entity.User user = userMapper.selectOne(queryWrapper);

            if (user == null) {
                throw new RuntimeException("用户不存在");
            }

            contractService.submitForReview(signingRequest.getContractId(), signingRequest.getOperator());
            response.put("success", true);
            response.put("message", "合同已成功提交至会签");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "提交失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 获取待签订合同列表
     */
    @GetMapping("/pending-signings")
    public ResponseEntity<Map<String, Object>> getPendingSignings(@RequestParam String operator) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 获取状态为APPROVED的合同（已审批，可以签订）
            List<Contract> contracts = contractService.getAllContracts().stream()
                    .filter(contract -> "APPROVED".equals(contract.getStatus()))
                    .collect(Collectors.toList());
            
            response.put("success", true);
            response.put("data", contracts);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取待签订合同失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 获取已签订合同列表
     */
    @GetMapping("/signed")
    public ResponseEntity<Map<String, Object>> getSignedContracts(@RequestParam String operator) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 使用ContractFlowService获取包含签订详情的合同列表
            List<SignedContractDTO> contracts = contractFlowService.getSignedContractsWithDetails();
            
            response.put("success", true);
            response.put("data", contracts);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取已签订合同失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 合同签订
     */
    @PostMapping("/sign")
    public ResponseEntity<Map<String, Object>> signContract(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long contractId = Long.valueOf(request.get("contractId").toString());
            String comment = (String) request.get("comment");
            String action = (String) request.get("action");
            String operator = (String) request.get("operator");
            String signDate = (String) request.get("signDate");

            // 构建签订信息
            String signingInfo = String.format("签订日期: %s", signDate);
            if (comment != null && !comment.trim().isEmpty()) {
                signingInfo += String.format(", 备注: %s", comment);
            }

            if ("SIGNED".equals(action)) {
                // 调用流程服务完成签订
                contractFlowService.completeSigning(contractId, operator, signingInfo);
                response.put("success", true);
                response.put("message", "合同签订成功");
            } else {
                // 拒绝签订，更新合同状态为REJECTED
                contractService.updateContractStatus(contractId, "REJECTED");
                response.put("success", true);
                response.put("message", "已拒绝签订合同");
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "签订操作失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}