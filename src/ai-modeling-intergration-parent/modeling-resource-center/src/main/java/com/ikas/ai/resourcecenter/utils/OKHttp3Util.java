package com.ikas.ai.resourcecenter.utils;


import okhttp3.OkHttpClient;

import java.time.Duration;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/6 15:13
 * @version: V1.0
 */
public class OKHttp3Util {
    private static OkHttpClient instance;

    private OKHttp3Util() {
    }

    public static OkHttpClient getInstance() {
        if (instance == null) {
            synchronized (OKHttp3Util.class) {
                if (instance == null) {
                    instance = new OkHttpClient.Builder()
                            .connectTimeout(Duration.ofSeconds(10))
                            .build();
                }
            }
        }
        return instance;
    }

}