package com.ikas.ai.server.module.model.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.model.ModelAppMonitorRuleConfig;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

/**
 * @author lv.yi
 * @see ModelApp
 */
public interface ModelAppMonitorRuleConfigDao extends BaseMapper<ModelAppMonitorRuleConfig> {

    @Delete("delete from t_model_app_monitor_rule_config where rule_id = #{ruleId}")
    void deleteByRuleId(Long ruleId);

    @Select("select count(0) from t_model_app_monitor_rule_config where  rule_id = #{ruleId}")
    Integer countByRuleId(Long ruleId);
}




