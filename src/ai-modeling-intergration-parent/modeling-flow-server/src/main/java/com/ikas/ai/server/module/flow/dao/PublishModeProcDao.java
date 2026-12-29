package com.ikas.ai.server.module.flow.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.flow.model.PublishModelProc;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Description: 流程发布dao
 * @Author: qi.yilai
 * @Date: 2022/11/1 15:10
 * @Version: 1.0.0
 **/
@Mapper
public interface PublishModeProcDao extends BaseMapper<PublishModelProc> {
}
