package com.ikas.ai.server.module.model.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.model.dao.ModelAppMonitorRuleConfigDao;
import com.ikas.ai.server.module.model.model.ModelAppMonitorRuleConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 针对表【t_model_app_monitor_rule_config】的数据库操作Service实现
 *
 * @author lv.yi
 */
@Service
@Slf4j
public class ModelAppMonitorRuleConfigService extends ServiceImpl<ModelAppMonitorRuleConfigDao, ModelAppMonitorRuleConfig> implements IService<ModelAppMonitorRuleConfig> {


}