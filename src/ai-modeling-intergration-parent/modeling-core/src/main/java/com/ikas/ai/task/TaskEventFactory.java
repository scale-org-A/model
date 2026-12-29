package com.ikas.ai.task;

import com.lmax.disruptor.EventFactory;

public class TaskEventFactory implements EventFactory<TaskEvent> {
    public TaskEvent newInstance() {
        return new TaskEvent();
    }
}
