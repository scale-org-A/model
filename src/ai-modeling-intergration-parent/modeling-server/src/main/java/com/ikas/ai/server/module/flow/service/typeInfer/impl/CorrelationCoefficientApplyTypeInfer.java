package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

/**
 * @author: xu.yi
 * @create time: 2024/1/24
 * @Description: 相关系数过滤应用(Corr过滤)组件类型推断
 * 状态：完成
 * 推断结果：不支持，因为需要根据输入模型来动态筛选输出字段
 */
@Component
public class CorrelationCoefficientApplyTypeInfer implements TypeInfer {
    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        return CommonTypeInferRespDTO.NOT_SUPPORT;
    }

    @Override
    public NodeType type() {
        return NodeType.CORRELATION_COEFFICIENT_APPLY;
    }
}