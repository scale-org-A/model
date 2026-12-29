package com.ikas.ai.resourcecenter.module.dataset.enums;

import com.ikas.ai.exception.BusinessException;
import org.apache.commons.lang3.StringUtils;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/6 15:15
 * @version: V1.0
 */
public enum JoinTypeEnum {
    leftJoin(" left join "), join(" inner join "), rightJoin(" right join ");

    public final String val;

    JoinTypeEnum(String val) {
        this.val = val;
    }

    public static String transfer(String joinType) {
        for (JoinTypeEnum type : JoinTypeEnum.values()) {
            if (StringUtils.equals(type.name(), joinType)) {
                return type.val;
            }
        }
        throw new BusinessException("type: " + joinType + " 表连接类型错误！！！");
    }
}
