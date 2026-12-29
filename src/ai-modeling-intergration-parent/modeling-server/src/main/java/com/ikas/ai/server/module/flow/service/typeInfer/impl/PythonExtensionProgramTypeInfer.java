package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

/**
 * @author: xu.yi
 * @create time: 2024/1/24
 * @Description: python扩展编程组件类型推断
 * 状态：完成
 * 推断结果：不支持，需要根据python代码来动态判断
 */
@Component
public class PythonExtensionProgramTypeInfer implements TypeInfer {
    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        return CommonTypeInferRespDTO.NOT_SUPPORT;
    }

    @Override
    public NodeType type() {
        return NodeType.PYTHON_EXTENSION_PROGRAM;
    }
}