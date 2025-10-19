package com.example.contract.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.contract.entity.Contract;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ContractMapper extends BaseMapper<Contract> {
}
