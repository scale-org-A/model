package com.ikas.ai.resourcecenter.module.mete.model.dto;

import com.ikas.ai.resourcecenter.config.basic.EditGroup;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @desc: 测点DTO
 * @author: wx
 * @date: 2023/11/3 16:21
 * @version: V1.0
 */
@Getter
@Setter
public class MeteDTO {

    /**
     * 主键
     */
    @NotNull(groups = {EditGroup.class}, message = "ID不能为空")
    private Long id;

    /**
     * 测点编码
     */
    @NotBlank(message = "测点编码不能为空")
    @Length(max = 50, message = "测点编码不能超过50个字符")
    private String meteCode;

    /**
     * 测点名称
     */
    @NotBlank(message = "测点名称不能为空")
    @Length(max = 100, message = "测点名称不能超过100个字符")
    private String meteName;

    /**
     * 源点
     */
    @NotBlank(message = "源点不能为空")
    @Length(max = 50, message = "源点不能超过50个字符")
    private String sourcePoint;

    /**
     * 单位
     */
    @Length(max = 10, message = "单位不能超过10个字符")
    private String unit;

    /**
     * 测点类型
     */
    @NotBlank(message = "测点类型不能为空")
    private String meteType;

    /**
     * 单元
     */
    //@NotBlank(message = "单元不能为空")
    private String setType;

    /**
     * 专业
     */
    //@NotBlank(message = "专业不能为空")
    private String profession;

    /**
     * 测点来源
     */
    //@NotBlank(message = "测点来源不能为空")
    private String meteSource;

    /**
     * 厂站
     */
//    @NotNull(message = "厂站不能为空")
    private Long plantStationId;

    /**
     * 厂站机组
     */
//    @NotNull(message = "厂站机组不能为空")
    private Long plantStationUnitId;

    /**
     * 通用点名
     */
    private Long plantStationPointId;

    private String valueL;

    private String valueLL;

    private String valueH;

    private String valueHH;

}
