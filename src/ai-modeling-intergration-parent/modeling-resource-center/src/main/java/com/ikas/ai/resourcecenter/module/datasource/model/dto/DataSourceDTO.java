package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import com.ikas.ai.resourcecenter.config.basic.APIGroup;
import com.ikas.ai.resourcecenter.config.basic.EditGroup;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.bind.annotation.RequestHeader;

import javax.validation.Valid;
import javax.validation.constraints.*;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/5 14:31
 * @version: V1.0
 */
@Getter
@Setter
public class DataSourceDTO<T> {

    /**
     * 主键
     */
    @NotNull(groups = {EditGroup.class}, message = "ID不能为空")
    private Long id;

    /**
     * 数据源名称
     */
    @NotBlank(message = "数据源名称不能为空")
    private String name;

    /**
     * 子类型
     */
    private String subType;

    /**
     * 连接状态：0异常,1正常
     */
    private Integer linkState;

    /**
     * 使用状态
     */
    @Min(value = 0, message = "使用状态错误：1启用,0禁用")
    @Max(value = 1, message = "使用状态错误：1启用,0禁用")
    @NotNull(message = "使用状态不能为空")
    private Integer useState;

    /**
     * 数据源描述
     */
    @Size(max = 200, message = "数据源描述长度不能超过200个字符")
    private String remark;

    /**
     * 备用字段
     */
    private String extend;

    /**
     * 数据源配置详情
     */
    @Valid
    @NotNull(groups = {APIGroup.class}, message = "数据源配置详情不能为空")
    private T detail;

}
