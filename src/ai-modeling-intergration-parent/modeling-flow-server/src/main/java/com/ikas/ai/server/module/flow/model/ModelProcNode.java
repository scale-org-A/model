package com.ikas.ai.server.module.flow.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.handler.ListLongHandler;
import com.ikas.ai.handler.ListStringHandler;
import lombok.Data;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

/**
 * @Description: 算法节点
 * @Author: qi.yilai
 * @Date: 2022/8/19 17:57
 * @Version: 1.0.0
 **/
@TableName(value = "t_model_proc_node", autoResultMap = true)
@Data
public class ModelProcNode {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long modelProcDefId;

    private Long modelProcNodeTypeId;

    private String modelProcNodeTypeName;

    private Byte cache;

    private String name;

    private String instanceId;

    private Boolean leaf;

    private Long parentId;

    @TableField(typeHandler = ListLongHandler.class)
    private List<Long> parentIds = Lists.newArrayList();

    @TableField(typeHandler = ListLongHandler.class)
    private List<Long> subIds = Lists.newArrayList();

    @TableField(typeHandler = ListStringHandler.class)
    private List<String> propExpressions = Lists.newArrayList();

    private String description;

    public boolean isRootNode() {
        return parentId == -1;
    }

    public boolean containParentId(Long parentId) {
        return parentIds.contains(parentId);
    }
}
