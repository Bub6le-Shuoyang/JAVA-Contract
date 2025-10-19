package com.example.contract.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.contract.entity.User;
import org.apache.ibatis.annotations.Mapper;
import java.util.Optional;

@Mapper
public interface UserMapper extends BaseMapper<User> {

}
