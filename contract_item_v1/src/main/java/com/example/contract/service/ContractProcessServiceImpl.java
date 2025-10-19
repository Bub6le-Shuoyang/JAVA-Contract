package com.example.contract.service;

import com.example.contract.dto.ProcessDTO;
import com.example.contract.dto.ProcessRequest;
import com.example.contract.entity.Contract;
import com.example.contract.entity.ContractProcess;
import com.example.contract.repository.ContractProcessRepository;
import com.example.contract.repository.ContractRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ContractProcessServiceImpl implements ContractProcessService {

    private final ContractProcessRepository repository;
    private final ContractRepository contractRepository;
    private final ContractFlowService contractFlowService;

    public ContractProcessServiceImpl(ContractProcessRepository repository,
                                      ContractRepository contractRepository,
                                      ContractFlowService contractFlowService) {
        this.repository = repository;
        this.contractRepository = contractRepository;
        this.contractFlowService = contractFlowService;
    }

    @Override
    public List<ProcessDTO> getProcessesByUserAndStatus(String username, String status) {
        String[] statuses = status.split(",");
        List<ContractProcess> processes = repository.findByOperatorAndStatusIn(username, Arrays.asList(statuses));
        return processes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProcessDTO> getPendingProcesses(String username) {
        return repository.findByOperatorAndStatus(username, "PENDING").stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void processAction(ProcessRequest request, String operator) {
        ContractProcess process = repository.findById(request.getProcessId())
                .orElseThrow(() -> new RuntimeException("流程记录不存在"));

        if (!process.getOperator().equals(operator)) {
            throw new RuntimeException("无权操作该流程");
        }

        process.setComment(request.getComment());
        process.setStatus(request.getAction().equalsIgnoreCase("PASS") ? "COMPLETED" : "REJECTED");
        process.setOperateTime(new Date());

        repository.save(process);

        // 检查会签是否完成
        if ("REVIEW".equals(process.getType())) {
            checkReviewCompletion(process.getContractId());
        }
    }

    @Override
    public List<ProcessDTO> getProcessesByContractId(Long contractId) {
        return repository.findByContractId(contractId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ContractProcess createProcess(Long contractId, String type, String operator) {
        ContractProcess process = new ContractProcess();
        process.setContractId(contractId);
        process.setType(type);
        process.setOperator(operator);
        process.setStatus("PENDING");
        return repository.save(process);
    }

    @Override
    @Transactional
    public void completeProcess(Long processId, String comment, String action) {
        ContractProcess process = repository.findById(processId)
                .orElseThrow(() -> new RuntimeException("流程记录不存在"));

        process.setComment(comment);
        process.setStatus(action.equalsIgnoreCase("PASS") ? "COMPLETED" : "REJECTED");
        process.setOperateTime(new Date());
        repository.save(process);

        // 检查会签是否完成
        if ("REVIEW".equals(process.getType())) {
            checkReviewCompletion(process.getContractId());
        }
    }

    @Override
    public boolean isAllProcessCompleted(Long contractId, String type) {
        List<ContractProcess> processes = repository.findByContractIdAndType(contractId, type);
        return !processes.isEmpty() &&
                processes.stream().allMatch(p -> "COMPLETED".equals(p.getStatus()));
    }

    @Override
    public List<ProcessDTO> getProcessesByContractName(String contractName) {
        List<Contract> contracts = contractRepository.findByNameContaining(contractName);
        if (contracts.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> contractIds = contracts.stream()
                .map(Contract::getId)
                .collect(Collectors.toList());

        List<ContractProcess> processes = repository.findByContractIdIn(contractIds);

        return processes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private boolean checkReviewCompletion(Long contractId) {
        List<ContractProcess> processes = repository.findByContractIdAndType(contractId, "REVIEW");
        boolean allProcessed = processes.stream()
                .noneMatch(p -> "PENDING".equals(p.getStatus()));

        boolean atLeastOneApproved = processes.stream()
                .anyMatch(p -> "COMPLETED".equals(p.getStatus()));

        if (allProcessed && atLeastOneApproved) {
            Contract contract = contractRepository.findById(contractId)
                    .orElseThrow(() -> new RuntimeException("合同不存在"));

            contract.setStatus("FINAL");
            contractRepository.save(contract);

            // 调用ContractFlowService提交审批
            contractFlowService.submitForApproval(contractId, "system");
            return true;
        }
        return false;
    }

    @Override
    @Transactional(transactionManager = "transactionManager")
    public void processAction(Long processId, String comment, String action, String operator) {
        log.info("Processing action - ProcessID: {}, Operator: {}, Action: {}",
                processId, operator, action);

        ContractProcess process = repository.findById(processId)
                .orElseThrow(() -> {
                    log.error("Process not found - ID: {}", processId);
                    return new RuntimeException("流程记录不存在或已被删除");
                });

        if (!process.getOperator().equals(operator)) {
            log.warn("Permission denied - Operator: {}, Expected: {}",
                    operator, process.getOperator());
            throw new RuntimeException("您无权处理此流程");
        }

        if (!"PENDING".equals(process.getStatus())) {
            log.warn("Invalid process status - Current: {}", process.getStatus());
            throw new RuntimeException("流程当前状态不可处理");
        }

        process.setComment(comment);
        process.setStatus(
                "PASS".equalsIgnoreCase(action) || "COMPLETED".equalsIgnoreCase(action)
                        ? "COMPLETED"
                        : "REJECTED"
        );
        process.setOperateTime(new Date());

        try {
            repository.save(process);
            log.info("Process updated successfully - ID: {}", processId);

            // 如果是会签流程，检查是否完成
            if ("REVIEW".equals(process.getType())) {
                checkReviewCompletion(process.getContractId());
            }
        } catch (Exception e) {
            log.error("Error saving process", e);
            throw new RuntimeException("保存流程失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(transactionManager = "transactionManager")
    public void processAction(String processIdStr, String comment, String action, String operator) {
        log.info("Processing action - ProcessID: {}, Operator: {}, Action: {}",
                processIdStr, operator, action);

        Long processId;
        try {
            processId = Long.parseLong(processIdStr);
        } catch (NumberFormatException e) {
            throw new RuntimeException("无效的流程ID");
        }

        ContractProcess process = repository.findById(processId)
                .orElseThrow(() -> {
                    log.error("Process not found - ID: {}", processId);
                    return new RuntimeException("流程记录不存在或已被删除");
                });

        if (!process.getOperator().equals(operator)) {
            log.warn("Permission denied - Operator: {}, Expected: {}",
                    operator, process.getOperator());
            throw new RuntimeException("您无权处理此流程");
        }

        if (!"PENDING".equals(process.getStatus())) {
            log.warn("Invalid process status - Current: {}", process.getStatus());
            throw new RuntimeException("流程当前状态不可处理");
        }

        process.setComment(comment);
        process.setStatus("COMPLETED".equalsIgnoreCase(action) || "PASS".equalsIgnoreCase(action)
                ? "COMPLETED"
                : "REJECTED");
        process.setOperateTime(new Date());

        try {
            repository.save(process);
            log.info("Process updated successfully - ID: {}", processId);

            // 如果是会签流程，检查是否完成
            if ("REVIEW".equals(process.getType())) {
                checkReviewCompletion(process.getContractId());
            }
        } catch (Exception e) {
            log.error("Error saving process", e);
            throw new RuntimeException("保存流程失败: " + e.getMessage());
        }
    }

    private ProcessDTO convertToDTO(ContractProcess process) {
        ProcessDTO dto = new ProcessDTO();
        Contract contract = contractRepository.findById(process.getContractId()).orElse(null);

        dto.setId(process.getId());
        dto.setContractId(process.getContractId());
        dto.setContractName(contract != null ? contract.getName() : "未知合同");
        dto.setType(process.getType());
        dto.setOperator(process.getOperator());
        dto.setComment(process.getComment());
        dto.setStatus(process.getStatus());
        dto.setOperateTime(process.getOperateTime());
        dto.setCreatedBy(contract != null ? contract.getCreatedBy() : "未知用户");
        dto.setCreatedTime(contract != null ? contract.getCreatedTime() : null);

        return dto;
    }
}