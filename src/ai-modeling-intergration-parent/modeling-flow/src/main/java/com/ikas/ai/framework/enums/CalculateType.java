package com.ikas.ai.framework.enums;

/**
 * @Description: 流程计算类型
 * @Author: qi.yilai
 * @Date: 2024/8/22 17:04
 * @Version: 1.0.0
 **/
public enum CalculateType {

    /**
     * 高性能(原生pandas, 处理的数据量小，处理快)
     */
    HIGH_PERFORM,

    /**
     * spark集群（处理的数据量大，处理相对慢）
     */
    SPARK;

    /**
     * 有默认值返回
     *
     * @param calcType
     * @return
     */
    public static CalculateType of(String calcType) {
        for (CalculateType calculateType : CalculateType.values()) {
            if (calculateType.name().equals(calcType)) {
                return calculateType;
            }
        }
        return null;
    }
}
