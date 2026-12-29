package com.ikas.ai.auth.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.OperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogDao extends BaseMapper<OperationLog> {
}
