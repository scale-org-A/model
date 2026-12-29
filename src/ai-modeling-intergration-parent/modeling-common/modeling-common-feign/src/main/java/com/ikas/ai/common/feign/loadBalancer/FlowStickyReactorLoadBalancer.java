package com.ikas.ai.common.feign.loadBalancer;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.*;
import org.springframework.cloud.loadbalancer.core.NoopServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.core.ReactorServiceInstanceLoadBalancer;
import org.springframework.cloud.loadbalancer.core.SelectedInstanceCallback;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Objects;

/**
 * @Description: 流程自定义负载均衡策略(基于流程id做黏连策略)
 *      <p>
 *          1. modeling-flow-server服务是有状态的服务，需要保证一个流程运行到一个服务实例上面
 *          2. modeling-flow-server服务多节点进行部署必须保证固定的流程id调用指定的节点实例，不能使用随机、轮询扥类似负载均衡，
 *              当流程启动产生流程实例位于指定的流程服务器，取消执行也必须指定的服务器进行取消
 *          2. 流程id 和 服务实例id进行绑定，必须header或者requestParam携带modelProcDefId 才能进行调用
 *      </p>
 * @Author: qi.yilai
 * @Date: 2023/10/24 15:06
 * @Version: 1.0.0
 **/
@Slf4j
public class FlowStickyReactorLoadBalancer implements ReactorServiceInstanceLoadBalancer {
    private static final String MODEL_PROC_DEF_ID = "modelProcDefId";
    private static final String CURRENT_FLOW_SERVER_ID = "current_flow_server_id";
    private static final int DEFAULT_FLOW_INSTANCE_COUNT = 1;

    private ObjectProvider<ServiceInstanceListSupplier> serviceInstanceListSupplierProvider;
    private String serviceId;
    private int flowInstanceCount;

    public FlowStickyReactorLoadBalancer(ObjectProvider<ServiceInstanceListSupplier> serviceInstanceListSupplierProvider, String serviceId, int flowInstanceCount) {
        this.serviceInstanceListSupplierProvider = serviceInstanceListSupplierProvider;
        this.serviceId = serviceId;
        this.flowInstanceCount = flowInstanceCount;
    }

    public FlowStickyReactorLoadBalancer(ObjectProvider<ServiceInstanceListSupplier> serviceInstanceListSupplierProvider, String serviceId) {
        this(serviceInstanceListSupplierProvider, serviceId, DEFAULT_FLOW_INSTANCE_COUNT);
    }

    @Override
    public Mono<Response<ServiceInstance>> choose(Request request) {
        ServiceInstanceListSupplier supplier = this.serviceInstanceListSupplierProvider.getIfAvailable(NoopServiceInstanceListSupplier::new);
        return supplier.get(request).next().map((serviceInstances) -> {
            return this.processInstanceResponse(supplier, serviceInstances, request);
        });
    }

    private Response<ServiceInstance> processInstanceResponse(ServiceInstanceListSupplier supplier, List<ServiceInstance> serviceInstances, Request request) {
        Response<ServiceInstance> serviceInstanceResponse = this.getInstanceResponse(serviceInstances, request);
        if (supplier instanceof SelectedInstanceCallback && serviceInstanceResponse.hasServer()) {
            ((SelectedInstanceCallback)supplier).selectedServiceInstance(serviceInstanceResponse.getServer());
        }

        return serviceInstanceResponse;
    }

    private Response<ServiceInstance> getInstanceResponse(List<ServiceInstance> instances, Request request) {
        if (instances.isEmpty()) {
            log.warn("无法找到服务: " + this.serviceId);
            return new EmptyResponse();
        } else if (instances.size() == 1 && this.flowInstanceCount == 1) {
            return new DefaultResponse(instances.get(0));
        } else {
            ServiceInstance serviceInstance = getBindServiceInstance(instances, request);
            if (Objects.isNull(serviceInstance)) {
                log.warn("无法找到服务: " + this.serviceId);
                return new EmptyResponse();
            }
            return new DefaultResponse(serviceInstance);
        }
    }

    private ServiceInstance getBindServiceInstance(List<ServiceInstance> instances, Request request) {
        RequestDataContext requestDataContext = (RequestDataContext)((DefaultRequest<?>)request).getContext();
        RequestData requestData = requestDataContext.getClientRequest();
        if (!requestData.getHeaders().containsKey(MODEL_PROC_DEF_ID)) {
            throw new UnsupportedOperationException(String.format("invoke server = %s, header must contain modelProcDefId attribute", this.serviceId));
        }
        long flowId =Long.parseLong(requestData.getHeaders().get(MODEL_PROC_DEF_ID).get(0));
        long chooseServerId = flowId % flowInstanceCount;
        for (ServiceInstance serviceInstance : instances) {
            String flowServerId = serviceInstance.getMetadata().get(CURRENT_FLOW_SERVER_ID);
            if (StringUtils.isNotEmpty(flowServerId) && Objects.equals(String.valueOf(chooseServerId), flowServerId)) {
                return  serviceInstance;
            }
        }
        log.warn("无法找到服务{}序号-{}: ", serviceId, chooseServerId);
        return null;
    }
}
