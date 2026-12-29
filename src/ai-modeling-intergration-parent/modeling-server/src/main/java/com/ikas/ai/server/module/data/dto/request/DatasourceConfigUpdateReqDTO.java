package com.ikas.ai.server.module.data.dto.request;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 数据源配置表新增的请求参数
 */
@Data
public class DatasourceConfigUpdateReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "数据源配置ID不能为空")
    private Long dataSourceConfigId;

    @NotNull(message = "数据库类型不能为空")
    private Integer datasourceTypeId;

    //ip
    private String host;
    //端口
    private Integer port;
    //用户名
    private String userName;
    //密码
    private String password;

    @NotEmpty(message = "数据库名不能为空")
    private String dbName;

    @NotEmpty(message = "表名不能为空")
    private String dbTable;

    //连接超时时长
    private Long timeout;

    //描述
    private String description;

    //    @NotEmpty(message = "连接地址不能为空")
    private String connUrl;

    //创建人真实名
    private String uploader;
    //创建人账号
    private String userAccount;
    //上传时间
    private Date uploadTime;

    /**
     * 其他信息 - 使用json保存
     */
    private JSONObject otherInfo;

    /**
     * 0为全量同步 1为断点续传
     */
    private Integer type=0;
}
