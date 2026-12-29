package com.ikas.ai.framework.event;

import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.flow.Flow;
import lombok.Data;

/**
 * @Description: 流程事件
 * @Author: qi.yilai
 * @Date: 2022/8/11 11:24
 * @Version: 1.0.0
 **/
@Data
public class FlowEvent extends Event {

    private FlowStatus status;

    private Flow owner;
}
