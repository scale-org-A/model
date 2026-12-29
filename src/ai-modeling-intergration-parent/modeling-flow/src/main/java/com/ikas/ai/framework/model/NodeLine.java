package com.ikas.ai.framework.model;

import com.ikas.ai.framework.enums.FlowDirection;
import lombok.Builder;
import lombok.Data;

/**
 * @Description: 算法节点连线
 * @Author: qi.yilai
 * @Date: 2022/10/9 11:04
 * @Version: 1.0.0
 **/
@Data
@Builder
public class NodeLine {

    private FlowDirection in;

    private FlowDirection out;

    private FlowDirection lineType;

    private Object attachValue;
}
