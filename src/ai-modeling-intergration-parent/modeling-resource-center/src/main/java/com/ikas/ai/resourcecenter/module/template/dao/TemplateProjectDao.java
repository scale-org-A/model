package com.ikas.ai.resourcecenter.module.template.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.template.model.TemplateProject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author: xu.yi
 * @create time: 2023/8/3
 * @Description: TODO
 */
@Mapper
public interface TemplateProjectDao extends BaseMapper<TemplateProject> {
    /**
     * 根据工程id, 获取可以使用的模板
     *
     * @param userName
     * @param tenantId
     * @param userId
     * @param modelProjectId
     * @return
     */
    List<TemplateProject> listByModelProjectId(
            @Param("userName") String userName,
            @Param("tenantId") Long tenantId,
            @Param("userId") Long userId,
            @Param("modelProjectId") Long modelProjectId);

    List<TemplateProject> listByUserSimple(@Param("userName") String userName,
                                           @Param("tenantId") Long tenantId,
                                           @Param("userId") Long userId);

}
