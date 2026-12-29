package com.ikas.ai.resourcecenter.module.datasource.model.po;

import lombok.Getter;
import lombok.Setter;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/8 14:00
 * @version: V1.0
 */
@Getter
@Setter
public class FileDataSource {

    /**
     * 需要存入clickhouse的表名
     */
    private String localTableName;

    /**
     * 需要存入clickhouse的表名
     */
    private String clusterTableName;

    /**
     * 文件路径前缀：minio对应bucket
     */
    private String pathPrefix;

    /**
     * 文件上传路径：minio对应object
     */
    private String filePath;

    /**
     * 临时访问地址
     */
    private String tempUrl;

    /**
     * 文件本地路径
     */
    private String localPath;

    /**
     * 写数据库状态：0处理中，1成功，2失败
     */
    private Integer writeState;

    /**
     * 是否同步远程服务器：0同步中，1成功，2失败
     */
    private Integer syncState;

    /**
     * 描述：暂存
     */
    private String remark;

}
