package com.ikas.ai.framework.event;

import lombok.Data;

/**
 * @Description: 事件对象
 * @Author: qi.yilai
 * @Date: 2022/8/11 10:53
 * @Version: 1.0.0
 **/
@Data
public class Event <E> {
    /**
     * 事件对象
     */
    private E target;

    /**
     * 发生时间
     */
    private long now;
}
