package com.ikas.ai.resourcecenter.module.components.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 组件来源枚举
 * @author wuyf
 * @date 2023/7/10 15:47
 */
@Getter
@AllArgsConstructor
public enum CompComeFromEnum {
    //组件来源 1=工程内共享，2=已分享资源中心，3=外部导入
//    IN_PRO(1, "工程内共享"),
    SHARE_CENTER(1, "自定义组件分享"),
    EXTERNAL_IMPORT(2, "外部导入");
    private Integer val;
    private String desc;
}
