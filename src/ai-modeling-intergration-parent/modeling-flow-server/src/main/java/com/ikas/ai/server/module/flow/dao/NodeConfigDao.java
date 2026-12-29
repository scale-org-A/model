package com.ikas.ai.server.module.flow.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.flow.model.NodeConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Description: 算法节点配置
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:08
 * @Version: 1.0.0
 **/
@Mapper
public interface NodeConfigDao extends BaseMapper<NodeConfig> {

}
