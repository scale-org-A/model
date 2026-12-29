package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import com.ikas.ai.resourcecenter.module.datasource.enums.ApiParamTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.ApiRespTypeEnum;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpMethod;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @desc: Api类型数据源
 * @author: wx
 * @date: 2023/7/5 14:30
 * @version: V1.0
 */
@Getter
@Setter
public class ApiDataSourceDTO {

    /**
     * 请求路径
     */
    @NotBlank(message = "请求路径不能为空")
    private String url;

    /**
     * 请求方法
     */
    @NotNull(message = "请求方法不能为空")
    private HttpMethod method;

    /**
     * 请求头信息
     */
    private Map<String, String> header;

    /**
     * 格式：param1,type,val;param2,type,val;...
     */
    private String params;

    /**
     * Api请求参数类型
     */
    @NotNull(message = "Api请求参数类型不能为空")
    private ApiParamTypeEnum paramType;

    /**
     * Api返回数据类型
     */
    @NotNull(message = "API返回数据类型不能为空")
    private ApiRespTypeEnum respType;

}
