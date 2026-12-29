package com.ikas.ai.server.module.data.utils;


import com.ikas.ai.common.redis.utils.RedisUtil;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class RoundRobinLoadBalancer {

    private String key;

    public RoundRobinLoadBalancer(String key) {
        this.key = key;
    }

    public void addService(List<String> services) {
        RedisUtil.Set.addAll(key, services);
    }

    //随机取出一个
    public String getNextService(String key) {
        Set<String> selectedService = RedisUtil.Set.getAll(key, String.class);
        List<String> list = selectedService.stream().collect(Collectors.toList());
        int index = ThreadLocalRandom.current().nextInt(list.size());
        return list.get(index);
    }

}