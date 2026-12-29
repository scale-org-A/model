package com.ikas.ai.resourcecenter.module.template.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.resourcecenter.module.template.model.Template;
import com.ikas.ai.resourcecenter.module.template.model.dto.TemplateDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author li.hexian
 */
@Mapper
public interface TemplateDao extends BaseMapper<Template> {
    List<Template> listQuery(@Param("user") SysUser user, @Param("templateDto") TemplateDto templateDto, @Param("idFilter") List<Long> idFilter);

    List<Template> listByUser(
            @Param("user") SysUser user,
            @Param("userWorkGroupIds") List<Long> userWorkGroupIds,
            @Param("templateDto")TemplateDto templateDto,
            @Param("idFilter") List<Long> idFilter
    );

    int countByTemplateName(
            @Param("user") SysUser user,
            @Param("userWorkGroupIds") List<Long> userWorkGroupIds,
            @Param("templateName")String templateName,
            @Param("templateId") Long templateId
    );

    List<Template> listByAuthorized(
            @Param("user") SysUser user,
            @Param("userWorkGroupIds") List<Long> userWorkGroupIds
    );

    List<Template> listAll(Long tenantId);
}
