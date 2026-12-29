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
@TableName("t_node_config_template")
@Data
public class NodeConfigTemplate {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long modelProcNodeTypeId;

    private String modelProcNodeTypeName;

    private String paramCnName;

    private String paramName;

    private String paramIndex;

    private String paramType;

    private Byte inputType;

    private String defaultValue;

    private Byte nullAble;

    private String remark;

}
