package com.ikas.ai.server.module.model.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * @author: xu.yi
 * @create time: 2023/11/16
 * @Description: model app的执行结果表
 */
@TableName("t_model_app_result_all")
@Data
public class ModelAppResult {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long appId;

    /**
     * 应用执行结果
     */
    private String result;

    /**
     * 1=流处理应用，2=同步处理应用
     */
    private Integer type;

    private Date createTime;
}