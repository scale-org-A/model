package com.ikas.ai.server.module.flow.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.flow.model.ModelProcInstance;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Description: 流程实例
 * @Author: qi.yilai
 * @Date: 2022/8/17 14:52
 * @Version: 1.0.0
 **/
@Mapper
public interface ModelProcInstanceDao extends BaseMapper<ModelProcInstance> {
}
