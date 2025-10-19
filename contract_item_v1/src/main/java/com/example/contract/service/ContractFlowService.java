package com.example.contract.service;

import com.example.contract.dto.ProcessDTO;
import com.example.contract.dto.SignedContractDTO;
import com.example.contract.entity.Contract;
import com.example.contract.entity.ContractProcess;
import com.example.contract.entity.User;
import com.example.contract.repository.ContractProcessRepository;
import com.example.contract.repository.ContractRepository;
import com.example.contract.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Transactional
@Service
public class ContractFlowService {

    private final ContractRepository contractRepository;
    private final ContractProcessRepository processRepository;
    private final UserRepository userRepository;

    public ContractFlowService(ContractRepository contractRepository,
                               ContractProcessRepository processRepository,
                               UserRepository userRepository) {
        this.contractRepository = contractRepository;
        this.processRepository = processRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void submitForReview(Long contractId, String submitter) {
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new RuntimeException("合同不存在"));

        if (!contract.getCreatedBy().equals(submitter)) {
            throw new RuntimeException("只有起草人可以提交会签");
        }

        contract.setStatus("REVIEW");
        contractRepository.save(contract);
    }

    @Transactional
    public void assignReviewers(Long contractId, List<String> reviewers, String assigner) {
        User assignerUser = userRepository.findByUsername(assigner)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (!"ADMIN".equals(assignerUser.getRole())) {
            throw new RuntimeException("只有管理员可以分配会签人员");
        }

        // 删除已有的待会签流程
        processRepository.deleteByContractIdAndTypeAndStatus(contractId, "REVIEW", "PENDING");

        // 创建新的会签流程
        for (String reviewer : reviewers) {
            ContractProcess process = new ContractProcess();
            process.setContractId(contractId);
            process.setType("REVIEW");
            process.setOperator(reviewer);
            process.setStatus("PENDING");
            processRepository.save(process);
        }
    }

    @Transactional
    public void completeReview(Long processId, String comment, String action, String reviewer) {
        ContractProcess process = processRepository.findById(processId)
                .orElseThrow(() -> new RuntimeException("流程不存在"));

        if (!process.getOperator().equals(reviewer)) {
            throw new RuntimeException("无权操作此流程");
        }

        process.setComment(comment);
        process.setStatus("PASS".equalsIgnoreCase(action) || "COMPLETED".equalsIgnoreCase(action)
                ? "COMPLETED"
                : "REJECTED");
        process.setOperateTime(new Date());
        processRepository.save(process);

        // 检查是否所有会签都完成
        checkReviewCompletion(process.getContractId());
    }

    private boolean checkReviewCompletion(Long contractId) {
        List<ContractProcess> processes = processRepository.findByContractIdAndType(contractId, "REVIEW");
        boolean allProcessed = processes.stream()
                .noneMatch(p -> "PENDING".equals(p.getStatus()));

        boolean atLeastOneApproved = processes.stream()
                .anyMatch(p -> "COMPLETED".equals(p.getStatus()));

        if (allProcessed && atLeastOneApproved) {
            Contract contract = contractRepository.findById(contractId)
                    .orElseThrow(() -> new RuntimeException("合同不存在"));

            // 会签完成后自动提交审批
            contract.setStatus("FINAL");
            contractRepository.save(contract);

            // 自动提交审批
            this.submitForApproval(contractId, "system");
            return true;
        }
        return false;
    }



    @Transactional
    public void submitForApproval(Long contractId, String submitter) {
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new RuntimeException("合同不存在"));

        if (!"FINAL".equals(contract.getStatus())) {
            throw new RuntimeException("只有定稿状态的合同可以提交审批");
        }

        // 更新合同状态为审批中
        contract.setStatus("APPROVAL");
        contractRepository.save(contract);

        // 为所有MANAGER创建审批流程
        List<User> managers = userRepository.findAll().stream()
                .filter(user -> "MANAGER".equalsIgnoreCase(user.getRole()))
                .collect(Collectors.toList());

        if (managers.isEmpty()) {
            throw new RuntimeException("没有可用的审批人（MANAGER）");
        }

        for (User manager : managers) {
            ContractProcess approveProcess = new ContractProcess();
            approveProcess.setContractId(contract.getId());
            approveProcess.setType("APPROVE");
            approveProcess.setOperator(manager.getUsername());
            approveProcess.setStatus("PENDING");
            processRepository.save(approveProcess);
        }
    }

    @Transactional
    public void assignApprovers(Long contractId, List<String> approvers, String assigner) {
        User assignerUser = userRepository.findByUsername(assigner)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (!"ADMIN".equals(assignerUser.getRole())) {
            throw new RuntimeException("只有管理员可以分配审批人员");
        }

        // 删除已有的待审批流程
        processRepository.deleteByContractIdAndTypeAndStatus(contractId, "APPROVE", "PENDING");

        // 创建新的审批流程
        for (String approver : approvers) {
            ContractProcess process = new ContractProcess();
            process.setContractId(contractId);
            process.setType("APPROVE");
            process.setOperator(approver);
            process.setStatus("PENDING");
            processRepository.save(process);
        }
    }

    @Transactional
    public void completeApproval(Long contractId, String comment, String action, String operator) {
        // 查找流程记录 - 现在使用contractId和operator查找
        ContractProcess process = processRepository.findByContractIdAndOperatorAndType(contractId, operator, "APPROVE")
                .orElseThrow(() -> new RuntimeException("未找到审批流程记录"));

        // 统一使用相同的状态更新逻辑
        process.setComment(comment);
        process.setStatus(
                "PASS".equalsIgnoreCase(action) || "COMPLETED".equalsIgnoreCase(action)
                        ? "COMPLETED"
                        : "REJECTED"
        );
        process.setOperateTime(new Date());
        processRepository.save(process);

        // 检查审批是否完成（所有审批人都处理完毕）
        checkApprovalCompletion(contractId);
    }

    @Transactional
    public void completeSigning(Long contractId, String signer, String signingInfo) {
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new RuntimeException("合同不存在"));

        if (!"APPROVED".equals(contract.getStatus())) {
            throw new RuntimeException("只有已审批的合同可以签订");
        }

        // 更新合同状态
        contract.setStatus("SIGNED");
        contractRepository.save(contract);

        // 记录签订流程 - 同样使用统一的逻辑
        ContractProcess process = new ContractProcess();
        process.setContractId(contractId);
        process.setType("SIGN");
        process.setOperator(signer);
        process.setStatus("COMPLETED"); // 签订总是视为完成
        process.setComment(signingInfo);
        process.setOperateTime(new Date());
        processRepository.save(process);
    }

    // 新增获取待审批合同方法
    public List<ProcessDTO> getPendingApprovals(String operator) {
        return processRepository.findByOperatorAndTypeAndStatus(operator, "APPROVE", "PENDING")
                .stream()
                .map(process -> {
                    ProcessDTO dto = new ProcessDTO();
                    contractRepository.findById(process.getContractId()).ifPresent(contract -> {
                        dto.setContractId(process.getContractId());
                        dto.setContractName(contract.getName());
                        dto.setType(process.getType());
                        dto.setOperator(process.getOperator());
                        dto.setStatus(process.getStatus());
                        dto.setCreatedBy(contract.getCreatedBy());
                        dto.setCreatedTime(contract.getCreatedTime());
                        dto.setClient(contract.getClient());
                    });
                    dto.setId(process.getId());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    // 新增获取已审批合同方法
    public List<ProcessDTO> getCompletedApprovals(String operator) {
        return processRepository.findByOperatorAndTypeAndStatusIn(operator, "APPROVE", List.of("COMPLETED", "REJECTED"))
                .stream()
                .map(process -> {
                    ProcessDTO dto = new ProcessDTO();
                    contractRepository.findById(process.getContractId()).ifPresent(contract -> {
                        dto.setContractId(process.getContractId());
                        dto.setContractName(contract.getName());
                        dto.setType(process.getType());
                        dto.setOperator(process.getOperator());
                        dto.setStatus(process.getStatus());
                        dto.setComment(process.getComment());
                        dto.setOperateTime(process.getOperateTime());
                        dto.setCreatedBy(contract.getCreatedBy());
                        dto.setCreatedTime(contract.getCreatedTime());
                        dto.setClient(contract.getClient());
                    });
                    dto.setId(process.getId());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    private void checkApprovalCompletion(Long contractId) {
        List<ContractProcess> processes = processRepository.findByContractIdAndType(contractId, "APPROVE");
        
        // 检查是否所有审批流程都已处理完毕（没有PENDING状态的）
        boolean allProcessed = processes.stream()
                .noneMatch(p -> "PENDING".equals(p.getStatus()));

        if (!allProcessed) {
            // 还有审批人未处理，不更新合同状态
            return;
        }

        // 所有审批人都已处理，检查结果
        boolean hasRejected = processes.stream()
                .anyMatch(p -> "REJECTED".equals(p.getStatus()));
        
        boolean allApproved = processes.stream()
                .allMatch(p -> "COMPLETED".equals(p.getStatus()));

        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new RuntimeException("合同不存在"));

        if (hasRejected) {
            // 如果有任何一个审批人拒绝，合同状态改为REJECTED
            contract.setStatus("REJECTED");
        } else if (allApproved) {
            // 如果所有审批人都通过，合同状态改为APPROVED
            contract.setStatus("APPROVED");
        }
        
        contractRepository.save(contract);
    }

    /**
     * 修复数据库中状态不一致的合同
     * 这个方法可以在系统启动时调用，或者通过管理接口手动调用
     */
    @Transactional
    public void fixInconsistentContractStatus() {
        // 查找所有状态为APPROVAL的合同
        List<Contract> approvalContracts = contractRepository.findAll().stream()
                .filter(contract -> "APPROVAL".equals(contract.getStatus()))
                .collect(Collectors.toList());

        for (Contract contract : approvalContracts) {
            checkApprovalCompletion(contract.getId());
        }

        // 查找所有状态为REJECTED但还有PENDING审批流程的合同
        List<Contract> rejectedContracts = contractRepository.findAll().stream()
                .filter(contract -> "REJECTED".equals(contract.getStatus()))
                .collect(Collectors.toList());

        for (Contract contract : rejectedContracts) {
            List<ContractProcess> processes = processRepository.findByContractIdAndType(contract.getId(), "APPROVE");
            boolean hasPending = processes.stream()
                    .anyMatch(p -> "PENDING".equals(p.getStatus()));
            
            if (hasPending) {
                // 如果有PENDING的审批流程，说明状态不一致，重新检查
                checkApprovalCompletion(contract.getId());
            }
        }
    }

    /**
     * 获取已签订合同列表，包含签订详细信息
     */
    public List<SignedContractDTO> getSignedContractsWithDetails() {
        // 查找所有状态为SIGNED的合同
        List<Contract> signedContracts = contractRepository.findAll().stream()
                .filter(contract -> "SIGNED".equals(contract.getStatus()))
                .collect(Collectors.toList());

        return signedContracts.stream()
                .map(contract -> {
                    SignedContractDTO dto = new SignedContractDTO();
                    
                    // 复制基本合同信息
                    dto.setId(contract.getId());
                    dto.setName(contract.getName());
                    dto.setClient(contract.getClient());
                    dto.setContent(contract.getContent());
                    dto.setCreatedTime(contract.getCreatedTime());
                    dto.setStatus(contract.getStatus());
                    dto.setAttachmentPath(contract.getAttachmentPath());
                    dto.setCreatedBy(contract.getCreatedBy());

                    // 查找对应的签订流程记录
                    List<ContractProcess> signProcesses = processRepository.findByContractIdAndType(contract.getId(), "SIGN");
                    if (!signProcesses.isEmpty()) {
                        // 获取最后一个签订记录（通常只有一个）
                        ContractProcess signProcess = signProcesses.get(signProcesses.size() - 1);
                        dto.setSignedBy(signProcess.getOperator());
                        dto.setSignedTime(signProcess.getOperateTime());
                        dto.setSigningInfo(signProcess.getComment());
                    }

                    return dto;
                })
                .collect(Collectors.toList());
    }
}