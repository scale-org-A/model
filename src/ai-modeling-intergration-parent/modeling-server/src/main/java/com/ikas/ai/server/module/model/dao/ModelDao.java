package com.ikas.ai.server.module.model.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.model.model.entity.Model;
import org.springframework.stereotype.Repository;

@Repository
public interface ModelDao extends BaseMapper<Model> {

}
