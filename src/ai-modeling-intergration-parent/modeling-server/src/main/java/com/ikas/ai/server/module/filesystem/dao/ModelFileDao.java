package com.ikas.ai.server.module.filesystem.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.filesystem.model.ModelFile;
import org.apache.ibatis.annotations.Mapper;

/**
 * 模型文件库
 * 
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2022-12-12 17:47:23
 */
@Mapper
public interface ModelFileDao extends BaseMapper<ModelFile>  {
	
}
