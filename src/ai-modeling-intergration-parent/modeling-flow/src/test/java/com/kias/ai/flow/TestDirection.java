package com.kias.ai.flow;

import com.ikas.ai.framework.enums.FlowDirection;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

/**
 * @Description: 测试Direction
 * @Author: qi.yilai
 * @Date: 2023/8/15 15:53
 * @Version: 1.0.0
 **/
@Slf4j
public class TestDirection {

    @Test
    public void testDirection() {
        log.info("{}", FlowDirection.isInputMEnum(FlowDirection.INPUT_M20));
        log.info("{}", FlowDirection.isInputDEnum(FlowDirection.INPUT_D34));
        log.info("{}", FlowDirection.isOutputDEnum(FlowDirection.INPUT_M20));
        log.info("{}", FlowDirection.isOutputDEnum(FlowDirection.OUTPUT_M98));
        log.info("{}", FlowDirection.isOutputMEnum(FlowDirection.OUTPUT_M98));
        log.info("{}", FlowDirection.isOutputDEnum(FlowDirection.OUTPUT_D39));
    }
}
