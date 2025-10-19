package com.example.contract.repository;

import com.example.contract.entity.Contract;
import com.example.contract.entity.ContractProcess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContractProcessRepository extends JpaRepository<ContractProcess, Long> {
    List<ContractProcess> findByContractIdAndType(Long contractId, String type);

    @Transactional
    @Modifying
    @Query("DELETE FROM ContractProcess p WHERE p.contractId = ?1 AND p.type = ?2 AND p.status = ?3")
    void deleteByContractIdAndTypeAndStatus(Long contractId, String type, String status);

    // 新增查询方法
    Optional<ContractProcess> findByContractIdAndOperatorAndType(Long contractId, String operator, String type);

    List<ContractProcess> findByOperatorAndTypeAndStatus(String operator, String type, String status);

    List<ContractProcess> findByOperatorAndTypeAndStatusIn(String operator, String type, List<String> statuses);
    List<ContractProcess> findByOperatorAndStatus(String operator, String status);
    // 新增的方法
    List<ContractProcess> findByContractId(Long contractId);

    List<ContractProcess> findByOperatorAndStatusIn(String operator, List<String> statuses);
    List<Contract> findByNameContaining(String name);
    List<ContractProcess> findByContractIdIn(List<Long> contractIds);
}