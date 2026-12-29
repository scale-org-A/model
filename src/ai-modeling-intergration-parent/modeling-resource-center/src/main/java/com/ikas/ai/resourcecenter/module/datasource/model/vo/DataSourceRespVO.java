package com.ikas.ai.resourcecenter.module.datasource.model.vo;

import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import lombok.Data;


/**
 * 接口视图实体
 *
 * @author dbh
 */
@Data
public class DataSourceRespVO extends DataSource {


    /**
     * 请求方式
     */
    private String httpMethod;


}
