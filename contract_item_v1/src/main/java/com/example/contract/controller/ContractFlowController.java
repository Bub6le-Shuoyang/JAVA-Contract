package com.example.contract.controller;

import com.example.contract.dto.*;
import com.example.contract.service.ContractFlowService;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/flow")
public class ContractFlowController {

    private final ContractFlowService flowService;

    public ContractFlowController(ContractFlowService flowService) {
        this.flowService = flowService;
    }

    @PostMapping("/submit-review")
    public Map<String, Object> submitForReview(@RequestBody FlowRequest request) {
        Map<String, Object> res = new HashMap<>();
        try {
            flowService.submitForReview(request.getContractId(), request.getOperator());
            res.put("success", true);
            res.put("message", "提交会签成功");
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    @PostMapping("/assign-reviewers")
    public Map<String, Object> assignReviewers(@RequestBody AssignRequest request) {
        Map<String, Object> res = new HashMap<>();
        try {
            flowService.assignReviewers(request.getContractId(), request.getAssignees(), request.getOperator());
            res.put("success", true);
            res.put("message", "分配会签人员成功");
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    @PostMapping("/complete-review")
    public Map<String, Object> completeReview(@RequestBody ProcessActionRequest request) {
        Map<String, Object> res = new HashMap<>();
        try {
            flowService.completeReview(request.getProcessId(), request.getComment(), request.getAction(), request.getOperator());
            res.put("success", true);
            res.put("message", "完成会签成功");
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    @PostMapping("/submit-approval")
    public Map<String, Object> submitForApproval(@RequestBody FlowRequest request) {
        Map<String, Object> res = new HashMap<>();
        try {
            flowService.submitForApproval(request.getContractId(), request.getOperator());
            res.put("success", true);
            res.put("message", "提交审批成功");
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    @PostMapping("/assign-approvers")
    public Map<String, Object> assignApprovers(@RequestBody AssignRequest request) {
        Map<String, Object> res = new HashMap<>();
        try {
            flowService.assignApprovers(request.getContractId(), request.getAssignees(), request.getOperator());
            res.put("success", true);
            res.put("message", "分配审批人员成功");
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    // 修改审批完成端点
    @PostMapping("/complete-approval")
    public Map<String, Object> completeApproval(@RequestBody ProcessActionRequest request) {
        Map<String, Object> res = new HashMap<>();
        try {
            flowService.completeApproval(
                    request.getContractId(),
                    request.getComment(),
                    request.getAction(),
                    request.getOperator()
            );
            res.put("success", true);
            res.put("message", "审批完成");
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    @PostMapping("/complete-signing")
    public Map<String, Object> completeSigning(@RequestBody SigningRequest request) {
        Map<String, Object> res = new HashMap<>();
        try {
            flowService.completeSigning(request.getContractId(), request.getOperator(), request.getSigningInfo());
            res.put("success", true);
            res.put("message", "合同签订完成");
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    // 新增获取待审批合同列表的端点
    @GetMapping("/pending-approvals")
    public Map<String, Object> getPendingApprovals(@RequestParam String operator) {
        Map<String, Object> res = new HashMap<>();
        try {
            List<ProcessDTO> contracts = flowService.getPendingApprovals(operator);
            res.put("success", true);
            res.put("data", contracts);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    // 新增获取已审批合同列表的端点
    @GetMapping("/completed-approvals")
    public Map<String, Object> getCompletedApprovals(@RequestParam String operator) {
        Map<String, Object> res = new HashMap<>();
        try {
            List<ProcessDTO> contracts = flowService.getCompletedApprovals(operator);
            res.put("success", true);
            res.put("data", contracts);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }
}