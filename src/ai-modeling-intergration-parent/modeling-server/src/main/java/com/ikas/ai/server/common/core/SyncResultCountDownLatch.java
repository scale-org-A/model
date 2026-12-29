package com.ikas.ai.server.common.core;

import java.util.concurrent.CountDownLatch;

/**
 * @Description: 绑定结果的CountDownLatch
 * @Author: qi.yilai
 * @Date: 2023/9/27 17:45
 * @Version: 1.0.0
 **/
public class SyncResultCountDownLatch extends CountDownLatch {
    /**
     * Constructs a {@code CountDownLatch} initialized with the given count.
     *
     * @param count the number of times {@link #countDown} must be invoked
     *              before threads can pass through {@link #await}
     * @throws IllegalArgumentException if {@code count} is negative
     */
    public SyncResultCountDownLatch(int count) {
        super(count);
    }

    private Object attachment;

    public void attach(Object attachment) {
        this.attachment = attachment;
    }

    public Object getAttachment() {
        return attachment;
    }
}
