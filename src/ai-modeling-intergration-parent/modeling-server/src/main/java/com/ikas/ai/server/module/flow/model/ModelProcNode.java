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
import java.util.Objects;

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

    // 0=未开启缓存， 1=开启缓存，-1=不支持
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

    @TableField(exist = false)
    private boolean add;

    public void addParentIds(ModelProcNode parentNode) {
        List<Long> ids = parentNode.getParentIds();
        ids.stream().forEach(id -> {
            if (! parentIds.contains(id)) {
                parentIds.add(id);
            }
        });
        if (! parentIds.contains(parentNode.getId())) {
            parentIds.add(parentNode.getId());
        }
    }
}
