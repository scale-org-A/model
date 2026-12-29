package com.ikas.file.test.thread_test;

public class TestHungrySingle {

    public static void main(String[] args) {
        Runnable task = () -> {
            HungrySingle.INSTANCE.setName(Thread.currentThread().getName());
        };

        // 创建并启动多个线程
        for (int i = 0; i < 10; i++) {
            Thread thread = new Thread(task, "Thread-" + i);
            thread.start();
        }
    }
}