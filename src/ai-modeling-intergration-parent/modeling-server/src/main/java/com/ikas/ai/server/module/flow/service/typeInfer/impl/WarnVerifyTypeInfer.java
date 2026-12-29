package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

/**
 * @Description: 参数验证不支持(类型推导依赖模型文件，java无法读取)
 * @Author: qi.yilai
 * @Date: 2023/10/23 16:18
 * @Version: 1.0.0
 **/
@Component
public class WarnVerifyTypeInfer implements TypeInfer {

    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        return CommonTypeInferRespDTO.NOT_SUPPORT;
    }

    @Override
    public NodeType type() {
        return NodeType.WARN_VERIFY;
    }
}
