package com.ikas.ai.auth.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.auth.dao.SysFillRuleDao;
import com.ikas.ai.auth.model.SysFillRule;
import com.ikas.ai.auth.service.SysFillRuleService;
import org.springframework.stereotype.Service;

/**
 * @Description: 填值规则
 * @Author: dbh
 * @Date: 2023-11-07
 * @Version: V1.0
 */
@Service(value = "sysFillRuleService")
public class SysFillRuleServiceImpl extends ServiceImpl<SysFillRuleDao, SysFillRule> implements SysFillRuleService {

}
