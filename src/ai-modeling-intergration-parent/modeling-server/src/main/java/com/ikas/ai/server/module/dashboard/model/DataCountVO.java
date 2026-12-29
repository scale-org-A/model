package com.ikas.ai.server.module.dashboard.model;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Builder
@Accessors(chain = true)
public class DataCountVO implements Serializable {
    //应用模板
    private Long appTemplates;
    //算法模型
    private Long algorithmModels;
    //内置组件
    private Long sysComp;
    //自定义组件
    private Long customComp;
    //api接入个数
    private Long apiNum;
    //文件数
    private Long fileNum;
    //数据库接入
    private Long databaseNum;
    //数据集
    private Long dataSetNum;
    //数据流接入
    private Long streamNum;
    //数据表
    private Long tableNum;
}
