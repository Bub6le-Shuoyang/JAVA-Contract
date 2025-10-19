package com.example.contract.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.contract.entity.Contract;
import com.example.contract.entity.ContractProcess;
import com.example.contract.entity.User;
import com.example.contract.mapper.ContractMapper;
import com.example.contract.mapper.ContractProcessMapper;
import com.example.contract.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class ContractServiceImpl implements ContractService {

    private final ContractMapper contractMapper;
    private final ContractProcessMapper contractProcessMapper;
    private final UserMapper userMapper; // 2. [修复] 声明 UserMapper 依赖


    public ContractServiceImpl(ContractMapper contractMapper,
                               ContractProcessMapper contractProcessMapper,
                               UserMapper userMapper) {
        this.contractMapper = contractMapper;
        this.contractProcessMapper = contractProcessMapper;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public boolean createContract(Contract contract, MultipartFile file) throws IOException {
        if (file != null && !file.isEmpty()) {
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            // 使用绝对路径，确保上传到项目根目录的uploads文件夹
            String uploadsDir = System.getProperty("user.dir") + File.separator + "uploads";
            String path = uploadsDir + File.separator + filename;
            
            log.info("开始文件上传 - 原始文件名: {}, 生成文件名: {}", file.getOriginalFilename(), filename);
            log.info("上传目录: {}", uploadsDir);
            log.info("完整路径: {}", path);
            
            File dest = new File(path);
            File uploadsDirectory = dest.getParentFile();
            
            // 检查并创建目录
            if (!uploadsDirectory.exists()) {
                boolean created = uploadsDirectory.mkdirs();
                log.info("创建uploads目录: {}, 结果: {}", uploadsDirectory.getAbsolutePath(), created);
            }
            
            // 检查目录权限
            log.info("目录是否存在: {}, 是否可写: {}", uploadsDirectory.exists(), uploadsDirectory.canWrite());
            
            try {
                file.transferTo(dest);
                // 存储相对路径用于访问
                contract.setAttachmentPath("uploads/" + filename);
                log.info("文件上传成功: {}, 文件大小: {} bytes", path, dest.length());
            } catch (Exception e) {
                log.error("文件上传失败: {}", e.getMessage(), e);
                throw new IOException("文件上传失败: " + e.getMessage(), e);
            }
        }

        contract.setCreatedTime(new Date());
        contract.setStatus("DRAFT");
        return contractMapper.insert(contract) == 1;
    }

    @Override
    public List<Contract> getAllContracts() {
        return contractMapper.selectList(null);
    }

    @Override
    public Contract getContractById(Long id) {
        return contractMapper.selectById(id);
    }

    @Override
    @Transactional
    public boolean updateContractStatus(Long id, String status) {
        Contract contract = contractMapper.selectById(id);
        if (contract == null) {
            return false;
        }
        contract.setStatus(status);
        return contractMapper.updateById(contract) == 1;
    }

    @Override
    @Transactional
    public boolean updateContractContent(Long id, String content) {
        Contract contract = contractMapper.selectById(id);
        if (contract == null) {
            return false;
        }
        contract.setContent(content);
        return contractMapper.updateById(contract) == 1;
    }

    @Override
    @Transactional
    public boolean updateContract(Contract contract, MultipartFile file) throws IOException {
        Contract existing = contractMapper.selectById(contract.getId());
        if (existing == null) {
            return false;
        }

        if (file != null && !file.isEmpty()) {
            // 删除旧文件
            if (existing.getAttachmentPath() != null) {
                String oldFilePath = System.getProperty("user.dir") + File.separator + existing.getAttachmentPath();
                try {
                    Files.deleteIfExists(Paths.get(oldFilePath));
                    log.info("删除旧文件: {}", oldFilePath);
                } catch (Exception e) {
                    log.warn("删除旧文件失败: {}", oldFilePath, e);
                }
            }

            // 保存新文件
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            String uploadsDir = System.getProperty("user.dir") + File.separator + "uploads";
            String path = uploadsDir + File.separator + filename;
            
            log.info("更新文件上传 - 原始文件名: {}, 生成文件名: {}", file.getOriginalFilename(), filename);
            log.info("上传目录: {}", uploadsDir);
            log.info("完整路径: {}", path);
            
            File dest = new File(path);
            File uploadsDirectory = dest.getParentFile();
            
            // 检查并创建目录
            if (!uploadsDirectory.exists()) {
                boolean created = uploadsDirectory.mkdirs();
                log.info("创建uploads目录: {}, 结果: {}", uploadsDirectory.getAbsolutePath(), created);
            }
            
            try {
                file.transferTo(dest);
                // 存储相对路径用于访问
                contract.setAttachmentPath("uploads/" + filename);
                log.info("文件更新成功: {}, 文件大小: {} bytes", path, dest.length());
            } catch (Exception e) {
                log.error("文件更新失败: {}", e.getMessage(), e);
                throw new IOException("文件更新失败: " + e.getMessage(), e);
            }
        } else {
            contract.setAttachmentPath(existing.getAttachmentPath());
        }

        return contractMapper.updateById(contract) == 1;
    }

    @Override
    @Transactional
    public boolean deleteContract(Long id) {
        try {
            Contract contract = contractMapper.selectById(id);
            if (contract == null) {
                return false;
            }

            // 检查是否可以删除（只有草稿或拒绝状态的合同可以删除）
            if (!"DRAFT".equals(contract.getStatus()) && !"REJECTED".equals(contract.getStatus())) {
                throw new RuntimeException("只有草稿或拒绝状态的合同可以删除");
            }

            // 删除相关流程记录
            QueryWrapper<ContractProcess> wrapper = new QueryWrapper<>();
            wrapper.eq("contract_id", id);
            contractProcessMapper.delete(wrapper);

            // 删除附件文件
            if (contract.getAttachmentPath() != null) {
                try {
                    String filePath = System.getProperty("user.dir") + File.separator + contract.getAttachmentPath();
                    Files.deleteIfExists(Paths.get(filePath));
                    log.info("删除附件文件: {}", filePath);
                } catch (IOException e) {
                    log.warn("删除附件文件失败: " + contract.getAttachmentPath(), e);
                }
            }

            // 删除合同
            return contractMapper.deleteById(id) == 1;
        } catch (Exception e) {
            log.error("删除合同失败", e);
            throw e;
        }
    }
    @Override
    @Transactional
    public void submitForReview(Long contractId, String username) {
        // 1. 查找主合同，如果不存在则抛出异常
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new RuntimeException("未找到ID为 " + contractId + " 的合同");
        }

        // 2. 检查合同状态，只有"草稿"状态才能提交
        if (!"DRAFT".equals(contract.getStatus())) {
            throw new RuntimeException("只有草稿状态的合同才能提交进行会签");
        }

        // 3. 查找被指派的会签员用户，如果不存在则抛出异常
        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.eq("username", username);
        User countersigner = userMapper.selectOne(userQueryWrapper);

        if (countersigner == null) {
            throw new RuntimeException("未找到用户名为 " + username + " 的用户");
        }

        // 4. 更新主合同的状态为"会签中"
        contract.setStatus("REVIEW");
        contractMapper.updateById(contract);

        // 5. 在 contract_process 表中创建一条新的待办记录
        ContractProcess process = new ContractProcess();
        process.setContractId(contractId);
        process.setType("REVIEW"); // 类型为会签
        process.setOperator(username); // 操作人为被指派的会签员用户名
        process.setStatus("PENDING"); // 状态为待处理
        // comment 和 operate_time 在处理前保持为null

        contractProcessMapper.insert(process);
    }
}