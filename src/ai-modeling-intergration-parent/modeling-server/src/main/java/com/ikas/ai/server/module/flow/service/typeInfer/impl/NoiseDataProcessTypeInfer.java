package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

/**
 * @author: xu.yi
 * @create time: 2023/11/24
 * @Description: 噪音数据处理类型推断
 * 状态：完成
 * 结果：默认，前置组件的输出结果
 */
@Component
public class NoiseDataProcessTypeInfer implements TypeInfer {
    @Override
    public NodeType type() {
        return NodeType.NOISE_DATA_PROCESS;
    }
}