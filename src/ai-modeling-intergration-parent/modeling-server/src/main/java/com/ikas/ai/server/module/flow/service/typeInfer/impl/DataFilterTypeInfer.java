package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

/**
 * @author: xu.yi
 * @create time: 2023/11/27
 * @Description: 条件过滤类型推断
 * 状态：已完成
 * 结果：默认，前一个组件的输出字段
 */
@Component
public class DataFilterTypeInfer implements TypeInfer {
    @Override
    public NodeType type() {
        return NodeType.DATA_FILTER;
    }
}