package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

/**
 * @Description: 多项式拟合类型推断(没有D输出不支持推断)
 *
 * @Author: qi.yilai
 * @Date: 2023/10/20 15:23
 * @Version: 1.0.0
 **/
@Component
public class FittingOfPolynomialTypeInfer implements TypeInfer {

    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        return CommonTypeInferRespDTO.NOT_SUPPORT;
    }

    @Override
    public NodeType type() {
        return NodeType.FITTING_OF_POLYNOMIAL;
    }
}
