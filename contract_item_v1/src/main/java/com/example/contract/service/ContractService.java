package com.example.contract.service;

import com.example.contract.entity.Contract;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

public interface ContractService {
    boolean createContract(Contract contract, MultipartFile file) throws IOException;
    List<Contract> getAllContracts();
    Contract getContractById(Long id);
    boolean updateContractStatus(Long id, String status);
    boolean updateContractContent(Long id, String content);
    boolean updateContract(Contract contract, MultipartFile file) throws IOException;
    boolean deleteContract(Long id);
    void submitForReview(Long contractId, String username);

}