package com.ikas.ai.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.auth.model.dto.DataRuleQueryDTO;
import com.ikas.ai.common.model.base.DataRule;

import java.util.List;

public interface DataRuleService extends IService<DataRule> {
    List<DataRule> pageQuery(DataRuleQueryDTO dataRule);
}
