package com.ikas.ai.resourcecenter.module.mete.model.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class MeteRealTimeQueryVO implements Serializable {

    private Long meteId;
    /**
     * 测点值
     */
    private Object meteValue;

    /**
     * 最后更新时间
     */
    private String lastUpdateTime;
    /**
     * 测点状态
     */
    private Integer state;

}
