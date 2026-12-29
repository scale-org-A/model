package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

/**
 * @author: xu.yi
 * @create time: 2023/11/27
 * @Description: 分类预测类型推断
 * 状态：完成
 * 推断结果：不支持，因为生成的附加字段在不同前置组件的情况下的产生规则不同且不清楚
 */
@Component
public class ClassificationForecastTypeInfer implements TypeInfer {
    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        return CommonTypeInferRespDTO.NOT_SUPPORT;
    }

    @Override
    public NodeType type() {
        return NodeType.CLASSIFICATION_FORECAST;
    }
}