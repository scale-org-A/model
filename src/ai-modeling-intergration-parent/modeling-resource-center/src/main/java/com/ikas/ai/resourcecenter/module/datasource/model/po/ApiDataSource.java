package com.ikas.ai.resourcecenter.module.datasource.model.po;

import com.ikas.ai.resourcecenter.module.datasource.enums.ApiParamTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.ApiRespTypeEnum;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpMethod;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/21 14:49
 * @version: V1.0
 */
@Getter
@Setter
public class ApiDataSource {

    /**
     * 请求路径
     */
    private String url;

    /**
     * 请求方法
     */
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
    private ApiParamTypeEnum paramType;

    /**
     * Api返回数据类型
     */
    private ApiRespTypeEnum respType;

}
