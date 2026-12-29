package com.ikas.ai.resourcecenter.module.modelmarket.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.modelmarket.model.ModelFile;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 模型文件库
 * 
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2022-12-12 17:47:23
 */
@Mapper
public interface ModelFileDao extends BaseMapper<ModelFile> {

    List<ModelFile> getProjectModelFileList(ModelFile modelFile);

}
