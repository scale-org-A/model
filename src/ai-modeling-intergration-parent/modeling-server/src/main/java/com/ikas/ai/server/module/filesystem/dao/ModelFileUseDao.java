package com.ikas.ai.server.module.filesystem.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.filesystem.dto.ModelFileUse;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 模型文件使用
 * 
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2022-12-01 14:58:38
 */
@Mapper
public interface ModelFileUseDao extends BaseMapper<ModelFileUse> {

    @Delete("delete from t_model_file_use where model_proc_def_id = #{id}")
    void deleteByDefId(@Param("id") Long id);
}
