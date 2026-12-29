package com.ikas.ai.server.module.flow.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @Description: 算法节点配置
 * @Author: qi.yilai
 * @Date: 2022/8/19 17:59
 * @Version: 1.0.0
 **/
@TableName("t_model_proc_node_type")
@Data
public class ModelProcNodeType {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String typeName;

    private String description;

    /**
     * 0=正常，1=废弃
     */
    private Boolean obsolete;

    /**
     * 分类id
     */
    private Long classifyId;

    private Boolean enable;

    private Boolean display;

    private String icon;

    private String functionDesc;

}
