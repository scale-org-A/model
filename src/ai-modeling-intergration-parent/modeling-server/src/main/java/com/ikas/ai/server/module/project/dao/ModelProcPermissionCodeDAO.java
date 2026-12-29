package com.ikas.ai.server.module.project.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.project.model.entity.ModelProcPermissionCode;
import org.apache.ibatis.annotations.Mapper;

/**
 * 参与的工程只读权限配置
 * 
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2022-11-08 12:07:25
 */
@Mapper
public interface ModelProcPermissionCodeDAO extends BaseMapper<ModelProcPermissionCode> {
	
}
