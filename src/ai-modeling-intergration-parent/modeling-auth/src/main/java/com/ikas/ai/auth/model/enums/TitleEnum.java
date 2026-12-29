package com.ikas.ai.auth.model.enums;


import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum TitleEnum {
    DATASOURCE_MANAGER("数据源管理"),
    STATION_INFO_MANAGER("厂站信息管理"),
    STATION_METE_MANAGER("厂站测点管理"),
    DATASET_MANAGER("数据集管理"),
    COMPONENT_MANAGER("组件库管理"),
    AI_MODEL_MANAGER("AI模型管理"),
    FLOW_TEMPLATE_MANAGER("流程模板管理"),
    FLOW_PROJECT("建模工程"),
    FLOW_PLATFORM("建模平台"),
    MODEL_APP_MANAGER("应用管理"),
    MODEL_APP_MONITOR("应用监测"),
    RESOURCE_RULE_CONFIG("资源规则配置"),
    RESOURCE_ALARM_PAGE("资源告警列表"),
    RESOURCE_STATISTICAL_ANALYSIS("资源统计分析"),
    DEPART_MANAGER("部门管理"),
    USER_MANAGER("用户管理"),
    ROLE_MANAGER("角色管理"),
    WORK_GROUP_MANAGER("工作组管理"),
    ;
    private String title;

    TitleEnum(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public static List<String> titles() {
        TitleEnum[] values = TitleEnum.values();
        return Arrays.stream(values).map(TitleEnum::getTitle).collect(Collectors.toList());
    }
}
