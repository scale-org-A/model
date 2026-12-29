package com.ikas.ai.gateway.handler;

import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.gateway.base.AbstractMap;
import com.ikas.ai.gateway.loader.DynamicRouteLoader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 路由刷新监听（实现方式：redis监听handler）
 * @author dbh
 * @date: 2022/4/21 10:55
 */
@Slf4j
@Component(value = GlobalConstants.LODER_ROUDER_HANDLER)
public class LoderRouderHandler implements RedisListenerHandler {

    @Resource
    private DynamicRouteLoader dynamicRouteLoader;


    @Override
    public void onMessage(AbstractMap message) {
        dynamicRouteLoader.refresh(message);
    }

}