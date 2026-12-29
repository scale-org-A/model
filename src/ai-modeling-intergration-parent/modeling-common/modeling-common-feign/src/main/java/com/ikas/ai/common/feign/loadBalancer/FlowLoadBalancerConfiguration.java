package com.ikas.ai.common.feign.loadBalancer;

import com.ikas.ai.common.constant.ServiceNameConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.loadbalancer.core.ReactorServiceInstanceLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * @Description: 针对流程服务
 *          modeling-flow使用特殊的负载均衡策略 {@link com.ikas.ai.common.feign.loadBalancer.FlowStickyReactorLoadBalancer}
 * @Author: qi.yilai
 * @Date: 2023/10/24 17:14
 * @Version: 1.0.0
 **/
public class FlowLoadBalancerConfiguration {

    @Value("${modeling.ai.flow.flowInstanceCount:1}")
    private int flowInstanceCount;

    @Bean
    public ReactorServiceInstanceLoadBalancer createFlowStickReactorLoadBalancer(Environment environment, LoadBalancerClientFactory loadBalancerClientFactory) {
        String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
        return new FlowStickyReactorLoadBalancer(loadBalancerClientFactory.getLazyProvider(name, ServiceInstanceListSupplier.class), ServiceNameConstants.MODELING_FLOW_SERVICE, flowInstanceCount);
    }
}
