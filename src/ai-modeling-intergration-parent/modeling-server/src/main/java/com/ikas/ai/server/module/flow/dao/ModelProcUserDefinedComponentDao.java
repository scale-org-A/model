package com.ikas.ai.server.module.flow.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.flow.model.ModelProcUserDefinedComponent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 操作自定义组件的mapper
 * @Author: qi.yilai
 * @Date: 2023/7/6 15:18
 * @Version: 1.0.0
 **/
@Mapper
public interface ModelProcUserDefinedComponentDao extends BaseMapper<ModelProcUserDefinedComponent> {

    List<ModelProcUserDefinedComponent> getAllComponentByProjectId(@Param("modelProjectId") Long modelProjectId,
                                                                   @Param("userName")String userName,
                                                                   @Param("userId")Long userId,
                                                                   @Param("tenantId")Long tenantId);

    List<ModelProcUserDefinedComponent> getResuorceTemplateByUser(@Param("userName") String userName,
                                           @Param("tenantId") Long tenantId,
                                           @Param("userId") Long userId);
}
