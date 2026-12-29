package com.ikas.ai.common.utils;

import lombok.extern.slf4j.Slf4j;

/**
 * 模块停止启动计时器
 * @author HXH
 */
@Slf4j
public class StopWatch {

    private long startTime = 0;
    private long stopTime = 0;
    private boolean running = false;

    public void start() {
        this.startTime = System.currentTimeMillis();
        this.running = true;
    }

    public void stop() {
        this.stopTime = System.currentTimeMillis();
        this.running = false;
    }

    // elaspsed time in milliseconds
    public long getElapsedTime() {
        long elapsed;
        if (running) {
            elapsed = (System.currentTimeMillis() - startTime);
        } else {
            elapsed = (stopTime - startTime);
        }
        return elapsed;
    }

    // elaspsed time in seconds
    public long getElapsedTimeSecs() {
        long elapsed;
        if (running) {
            elapsed = ((System.currentTimeMillis() - startTime) / 1000);
        } else {
            elapsed = ((stopTime - startTime) / 1000);
        }
        return elapsed;
    }

    // sample usage
    public static void main(String[] args) {
        StopWatch s = new StopWatch();
        s.start();
        // code you want to time goes here
        s.stop();
        log.debug("elapsed time in milliseconds: " + s.getElapsedTime());
    }
}
