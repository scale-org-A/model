package com.ikas.ai.server.module.model.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.model.ModelAppMonitorRule;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author lv.yi
 * @see ModelApp
 */
public interface ModelAppMonitorRuleDao extends BaseMapper<ModelAppMonitorRule> {

    @Select("select * from t_model_app_monitor_rule where rule_name=#{ruleName} and tenant_id=#{tenantId} limit 1")
    ModelAppMonitorRule findByRuleName(@Param("ruleName") String ruleName, @Param("tenantId") Long tenantId);

    @Select("select * from t_model_app_monitor_rule where rule_no=#{ruleNo} and tenant_id=#{tenantId} limit 1")
    ModelAppMonitorRule findByRuleNo(@Param("ruleNo") String ruleNo, @Param("tenantId") Long tenantId);

    @Select("select * from t_model_app_monitor_rule where bind_param_name=#{paramName} and tenant_id=#{tenantId} and status= 1 limit 1")
    ModelAppMonitorRule findByParamAndStatus(@Param("paramName") String paramName, @Param("tenantId") Long tenantId);

    @Select("select * from t_model_app_monitor_rule where bind_param_name=#{paramName} and tenant_id=#{tenantId} limit 1")
    ModelAppMonitorRule findByParam(@Param("paramName") String paramName, @Param("tenantId") Long tenantId);

    @Select("select * from t_model_app_monitor_rule where tenant_id=#{tenantId}")
    List<ModelAppMonitorRule> findByTenantId(@Param("tenantId") Long tenantId);
}




