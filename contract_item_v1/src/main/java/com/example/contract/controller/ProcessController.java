package com.example.contract.controller;

import com.example.contract.dto.ProcessActionRequest;
import com.example.contract.dto.ProcessDTO;
import com.example.contract.dto.ProcessRequest;
import com.example.contract.entity.ContractProcess;
import com.example.contract.service.ContractProcessService;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/process")
@CrossOrigin
public class ProcessController {

    private final ContractProcessService service;

    public ProcessController(ContractProcessService service) {
        this.service = service;
    }

    @GetMapping("/pending")
    public Map<String, Object> getPendingProcesses(@RequestParam String username) {
        Map<String, Object> res = new HashMap<>();
        try {
            List<ProcessDTO> pendingProcesses = service.getPendingProcesses(username);
            res.put("success", true);
            res.put("data", pendingProcesses);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", "获取待处理流程失败: " + e.getMessage());
        }
        return res;
    }
    @PostMapping("/handle")
    public Map<String, Object> handleProcess(@RequestBody ProcessActionRequest request) {
        Map<String, Object> res = new HashMap<>();
        try {
            service.processAction(request.getProcessId(),
                    request.getComment(),
                    request.getAction(),
                    request.getOperator());
            res.put("success", true);
            res.put("message", "处理成功");
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }
    @GetMapping("/contract/{username}")
    public Map<String, Object> getProcessesByUser(@PathVariable String username,
                                                  @RequestParam String status) {
        Map<String, Object> res = new HashMap<>();
        try {
            List<ProcessDTO> processes = service.getProcessesByUserAndStatus(username, status);
            res.put("success", true);
            res.put("data", processes);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", "获取流程失败: " + e.getMessage());
        }
        return res;
    }

    @PostMapping("/create")
    public Map<String, Object> createProcess(@RequestParam Long contractId,
                                             @RequestParam String type,
                                             @RequestParam String operator) {
        Map<String, Object> res = new HashMap<>();
        try {
            ContractProcess process = service.createProcess(contractId, type, operator);
            res.put("success", true);
            res.put("data", process);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    @GetMapping("/check-completion")
    public Map<String, Object> checkProcessCompletion(@RequestParam Long contractId,
                                                      @RequestParam String type) {
        Map<String, Object> res = new HashMap<>();
        res.put("success", true);
        res.put("completed", service.isAllProcessCompleted(contractId, type));
        return res;
    }

    @GetMapping("/by-contract-name")
    public Map<String, Object> getProcessesByContractName(@RequestParam String contractName) {
        Map<String, Object> res = new HashMap<>();
        try {
            List<ProcessDTO> processes = service.getProcessesByContractName(contractName);
            res.put("success", true);
            res.put("data", processes);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", "获取流程失败: " + e.getMessage());
        }
        return res;
    }
}