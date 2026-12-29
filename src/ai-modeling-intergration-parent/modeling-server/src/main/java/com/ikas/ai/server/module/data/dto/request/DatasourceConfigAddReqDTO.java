package com.ikas.ai.server.module.data.dto.request;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 数据源配置表新增的请求参数
 */
@Data
public class DatasourceConfigAddReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;


    //工程ID
    @NotNull(message = "工程ID不能为空")
    private Long modelProjectId;


    //数据集ID
    @NotNull(message = "数据集ID不能为空")
    private Long dataSetId;

    //数据库类型
    @NotNull(message = "数据库类型不能为空")
    private Integer datasourceTypeId;

    //连接地址单机
    private String host;
    //端口
    private Integer port;
    //用户名
    private String userName;
    //密码
    private String password;

    //数据库名
//    @NotEmpty(message = "数据库名不能为空")
    private String dbName;

    //表名
//    @NotEmpty(message = "表名不能为空")
    private String dbTable;

    //连接超时时长
    private Long timeout;

    //描述
    private String description;

    //连接地址不能为空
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

}
