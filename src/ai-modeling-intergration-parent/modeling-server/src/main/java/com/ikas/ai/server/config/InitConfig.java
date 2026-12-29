package com.ikas.ai.server.config;

import com.ikas.ai.ploy.BasePloy;
import com.ikas.ai.utils.PloyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @author dengbaohui
 * reids 相关bean的配置
 */
@Configuration
public class InitConfig {

    @Autowired(required = false)
    public void initPloy(List<BasePloy<?>> ploys) {
        PloyUtils.init(ploys);
    }
}