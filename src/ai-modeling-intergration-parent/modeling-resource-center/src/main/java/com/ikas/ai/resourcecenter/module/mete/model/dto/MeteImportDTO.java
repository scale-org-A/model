package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @Classname MeteImportDTO
 * @Description TODO
 * @Version 1.0.0
 * @Date 2023/7/19 20:05
 * @Created by chen.junhong
 */
@Data
public class MeteImportDTO {


    /**
     * 测点id(原始数据id)
     */
    @NotBlank(message="不能为空")
    private String meteId;

    /**
     * 测点编码
     */
    @NotBlank(message="不能为空")
    private String meteCode;

    /**
     * 测点名称
     */
    @NotBlank(message="不能为空")
    private String meteName;

    /**
     * 单位
     */
    @NotBlank(message="不能为空")
    private String unit;

    /**
     * 测点类型
     */
    private String meteType;

    /**
     * 单元
     */
    private String setType;

    /**
     * 专业
     */
    private String profession;

    /**
     * 测点来源
     */
    private String meteSource;

    private String valueL;

    private String valueLL;

    private String valueH;

    private String valueHH;
}
