package com.ikas.ai.server.tdengine;

import lombok.Builder;
import lombok.Data;

/**
 * 煤磨机数据
 */
@Data
@Builder
public class MMJData {

    private long time;

    private Double value;
}
