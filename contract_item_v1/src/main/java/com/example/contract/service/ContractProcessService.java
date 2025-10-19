package com.example.contract.service;

import com.example.contract.dto.ProcessDTO;
import com.example.contract.dto.ProcessRequest;
import com.example.contract.entity.ContractProcess;

import java.util.List;

public interface ContractProcessService {
    List<ProcessDTO> getPendingProcesses(String username);
    void processAction(ProcessRequest request, String operator);
    List<ProcessDTO> getProcessesByContractId(Long contractId);
    ContractProcess createProcess(Long contractId, String type, String operator);
    void completeProcess(Long processId, String comment, String action);
    boolean isAllProcessCompleted(Long contractId, String type);
    List<ProcessDTO> getProcessesByUserAndStatus(String username, String status);

    // ✅ 新增声明，必须有！
    void processAction(Long processId, String comment, String action, String operator);
    void processAction(String processId, String comment, String action, String operator); // 关键补充
    List<ProcessDTO> getProcessesByContractName(String contractName);
}
