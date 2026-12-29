package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpMethod;

import javax.validation.constraints.NotBlank;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/20 16:51
 * @version: V1.0
 */
@Getter
@Setter
public class StreamDataSourceDTO extends DataSourceDTO<Object> {

    /**
     * 链接地址
     */
    @NotBlank(message = "url不能为空")
    private String url;

    /**
     * 请求方法
     */
    private HttpMethod method;

}
