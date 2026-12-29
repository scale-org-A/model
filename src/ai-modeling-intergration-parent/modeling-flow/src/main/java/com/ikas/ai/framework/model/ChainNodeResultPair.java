package com.ikas.ai.framework.model;

import com.ikas.ai.framework.enums.AlgorithmType;
import com.ikas.ai.framework.node.ChainNode;
import lombok.Builder;
import lombok.Data;

/**
 * @Description: 算法节点执行结果
 * @Author: qi.yilai
 * @Date: 2022/8/13 14:46
 * @Version: 1.0.0
 **/
@Data
@Builder
public class ChainNodeResultPair<R> {

    private boolean success;

    private ChainNode node;

    private AlgorithmType algorithmType;

    private R result;

    private String message;

    private String warning;
}
