package com.ikas.ai.server.module.flow.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.flow.model.ModelProcNodeClassify;
import com.ikas.ai.server.module.flow.model.ModelProcNodeType;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Description: 算法分类DAO
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:06
 * @Version: 1.0.0
 **/
@Mapper
public interface ModelProcNodeClassifyDao extends BaseMapper<ModelProcNodeClassify> {

}
