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
@TableName("t_model_proc_node_line")
@Data
public class ModelProcNodeLine {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long modelProcDefId;

    private Long fromNode;

    private Long toNode;

    private String mark;

    private String outMark;

    private String inMark;

    private String attachValue;
}
