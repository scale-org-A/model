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
@TableName("t_node_config")
@Data
public class NodeConfig {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long modelProcDefId;

    private Long modelProcNodeId;

    private String paramName;

    private Long paramIndex;

    private String paramValue;
}
