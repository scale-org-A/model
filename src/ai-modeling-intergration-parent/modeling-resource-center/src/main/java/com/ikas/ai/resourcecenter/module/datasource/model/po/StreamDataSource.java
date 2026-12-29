package com.ikas.ai.resourcecenter.module.datasource.model.po;

import com.ikas.ai.resourcecenter.module.datasource.enums.StreamTypeEnum;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpMethod;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/20 17:17
 * @version: V1.0
 */
@Getter
@Setter
public class StreamDataSource {

    private StreamTypeEnum streamType;

    private String url;

    /**
     * 请求方法
     */
    private HttpMethod method;

}
