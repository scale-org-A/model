package com.ikas.ai.server.module.data.entity;

import lombok.Data;

import java.util.Date;

/**
 * 数据源配置表
 */
@Data
public class DatasourceConfig {

    /**
     * 工程ID
     */
    private Long modelProjectId;

    /**
     * 数据集ID
     */
    private Long dataSetId;

    /**
     * 数据库类型
     */
    private Integer datasourceTypeId;

    /**
     * 服务器IP
     */
    private String host;

    /**
     * 端口号
     */
    private Integer port;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 密码
     */
    private String password;

    /**
     * 数据库名
     */
    private String dbName;

    /**
     * 表名
     */
    private String dbTable;

    /**
     * 连接超时时长
     */
    private Long timeout;

    /**
     * 描述
     */
    private String description;

    /**
     * 连接地址
     */
    private String connUrl;

    /**
     *
     */
    private String creator;

    private Date createTime;

    private Date updateTime;

    private String collectionName;

    private Long tempId;

}
