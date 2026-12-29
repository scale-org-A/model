package com.ikas.ai.server.module.project.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.util.Date;

@TableName("t_model_project")
@Data
public class ModelProject extends Model<ModelProject> {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String name;

    private String description;

    private String imgUrl;

    private Date createTime;

    private Date updateTime;

    private String creator;

    private Long tenantId;
}
