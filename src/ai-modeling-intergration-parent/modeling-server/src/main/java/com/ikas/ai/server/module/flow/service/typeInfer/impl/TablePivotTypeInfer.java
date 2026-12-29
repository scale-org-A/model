package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

/**
 * @author: xu.yi
 * @create time: 2024/1/10
 * @Description: 表格透视类型推断
 * 状态：完成
 * 推断结果：不支持，因为需要读取前置组件的数据值才能推断动态生成的列名
 */
@Component
public class TablePivotTypeInfer implements TypeInfer {
    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        return CommonTypeInferRespDTO.NOT_SUPPORT;
    }

    @Override
    public NodeType type() {
        return NodeType.TABLE_PIVOT;
    }
}