package com.ikas.ai.server.module.model.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@TableName("t_model")
@Data
public class Model implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String name;

    private String filePath;

    private String fileName;

    private Date createTime;

    private Date updateTime;

    private String createBy;

    private Long tenantId;

    private Long modelProcDefId;

    private Long modelProcInstanceId;

    private Long modelProcNodeId;

    private Integer type;

    private String modelProcNodeName;

    /**
     * 建模工程id
     */
    private Long modelProjectId;

    /**
     * 模型来源 0：平台构建，1：外部导入, -1建模生成
     */
    private Integer modelSource;

}

