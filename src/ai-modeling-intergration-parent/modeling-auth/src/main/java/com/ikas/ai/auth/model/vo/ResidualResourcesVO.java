package com.ikas.ai.auth.model.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class ResidualResourcesVO implements Serializable {
    //核数
    private long cores;
    //内存
    private long memory;
    //磁盘容量
    private double diskCapacity;

}
