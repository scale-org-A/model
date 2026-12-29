package com.ikas.ai.server.module.flow.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @Description: 算法节点
 * @Author: qi.yilai
 * @Date: 2022/8/19 17:57
 * @Version: 1.0.0
 **/
@TableName("t_model_proc_node_history")
@Data
public class ModelProcNodeHistory {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long modelProcDefId;

    private Long modelProcInstanceId;

    private Long modelProcNodeTypeId;

    private Long modelProcNodeId;

    private String modelProcNodeTypeName;

    private String name;

    private String instanceId;

    private String description;
}
