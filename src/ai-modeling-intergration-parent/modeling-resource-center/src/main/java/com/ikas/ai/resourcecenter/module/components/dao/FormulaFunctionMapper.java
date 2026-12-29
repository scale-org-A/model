package com.ikas.ai.resourcecenter.module.components.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.components.model.po.FormulaFunction;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FormulaFunctionMapper extends BaseMapper<FormulaFunction> {
    List<String> getTypeList();
}
