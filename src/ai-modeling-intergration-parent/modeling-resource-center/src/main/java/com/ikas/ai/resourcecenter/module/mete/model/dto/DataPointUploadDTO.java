package com.ikas.ai.resourcecenter.module.mete.model.dto;

import com.ikas.ai.resourcecenter.config.basic.EditGroup;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * @desc: 测点数据上传DTO
 * @author: wx
 * @date: 2023/7/7 17:00
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointUploadDTO {

    /**
     * 主键
     */
    @NotNull(groups = {EditGroup.class}, message = "ID不能为空")
    private Long id;

    /**
     * 数据名称
     */
    @NotBlank(message = "数据名称不能为空")
    @Length(max = 30, message = "数据名称不能超过30个字符")
    private String name;

    /**
     * 数据源ID
     */
    @NotNull(message = "数据源ID不能为空")
    private Long datasourceId;

    /**
     * 数据库名称
     */
    @NotBlank(message = "数据库名称不能为空")
    private String databaseName;

    /**
     * 数据描述
     */
    @Length(max = 200, message = "数据描述不能超过30个字符")
    private String desc;

    /**
     * 主机IP
     */
    @NotBlank(message = "主机IP不能为空")
    @Pattern(regexp = "^(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$", message = "请输入正确格式的IP地址")
    private String host;

    /**
     * 主机端口
     */
    @NotNull(message = "主机端口不能为空")
    private int port;

    /**
     * 账号
     */
    @NotBlank(message = "访问账号不能为空")
    private String username;

    /**
     * 密码
     */
    private String password;

}
