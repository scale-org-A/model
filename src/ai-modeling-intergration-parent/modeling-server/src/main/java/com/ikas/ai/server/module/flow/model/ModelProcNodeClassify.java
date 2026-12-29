package com.ikas.ai.server.module.flow.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @Description: 算法分类
 * @Author: qi.yilai
 * @Date: 2024/8/20 15:52
 * @Version: 1.0.0
 **/
@Data
@TableName(value = "t_model_proc_node_classify", autoResultMap = true)
public class ModelProcNodeClassify {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String name;

    private Integer level;

    private Long parentId;

    private String icon;

    private Integer sort;
}
