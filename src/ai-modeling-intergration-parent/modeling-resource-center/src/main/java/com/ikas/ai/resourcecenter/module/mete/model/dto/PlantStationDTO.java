package com.ikas.ai.resourcecenter.module.mete.model.dto;

import com.ikas.ai.resourcecenter.config.basic.EditGroup;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @desc: 厂区DTO
 * @author: wx
 * @date: 2023/7/7 17:00
 * @version: V1.0
 */
@Getter
@Setter
public class PlantStationDTO {

    /**
     * 主键
     */
    @NotNull(groups = {EditGroup.class}, message = "ID不能为空")
    private Long id;

    /**
     * 厂区名称
     */
    @NotBlank(message = "厂区名称不能为空")
    @Length(max = 30, message = "厂区名称不能超过30个字符")
    private String name;

    /**
     * 厂区类型
     */
    //@NotBlank(message = "厂区类型不能为空")
    private String type;

    /**
     * 厂区描述
     */
    @Length(max = 300, message = "厂区描述不能超过300个字符")
    private String desc;

}
