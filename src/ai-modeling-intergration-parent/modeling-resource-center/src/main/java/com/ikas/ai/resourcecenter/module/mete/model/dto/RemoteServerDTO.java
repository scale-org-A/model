package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/26 10:20
 * @version: V1.0
 */
@Getter
@Setter
public class RemoteServerDTO {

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
    @NotBlank(message = "访问密码不能为空")
    private String password;

}
