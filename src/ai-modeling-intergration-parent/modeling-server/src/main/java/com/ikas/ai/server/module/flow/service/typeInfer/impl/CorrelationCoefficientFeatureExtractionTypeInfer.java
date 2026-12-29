package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

/**
 * @author: xu.yi
 * @create time: 2023/11/24
 * @Description: 相关系数计算类型推断
 * 状态：已完成
 * 不支持原因：需要获取组件执行的结果才能判断输出的列有哪些，但是组件结果无法获取
 */
@Component
public class CorrelationCoefficientFeatureExtractionTypeInfer implements TypeInfer {
    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        return CommonTypeInferRespDTO.NOT_SUPPORT;
    }

    @Override
    public NodeType type() {
        return NodeType.CORRELATION_COEFFICIENT_FEATURE_EXTRACTION;
    }
}