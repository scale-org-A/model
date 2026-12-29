package com.ikas.ai.resourcecenter.module.mete.model.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @desc: 数据源信息VO
 * @author: wx
 * @date: 2023/10/26 10:23
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointDBNameVO {

    private Long datasourceId;

    private String datasourceName;

    private String ip;

    private List<String> databaseNames;
}
