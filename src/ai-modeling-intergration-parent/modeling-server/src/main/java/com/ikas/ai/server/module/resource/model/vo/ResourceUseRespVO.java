package com.ikas.ai.server.module.resource.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Objects;

@Data
public class ResourceUseRespVO implements Serializable {

    private final static Long serialVersionUID = 1L;

    //参数id
    private Long appId;

    private Long versionId;

    private String name;

    private String isPublish;

    private String type;

    private String appType;

    private Long projectId;

    private String projectName;

    private Long flowId;

    private String flowName;
    //流程实例id
    private Long objectId;
    //cpu内存
    private String cpuMemory;
    //最大cpu 内存
    private String cpuMemoryMax;

    private String disk;
    //最大磁盘
    private String diskMax;

    private String qps;
    //最大qps
    private String qpsMax;
    //告警级别
    private String level;
    //服务名称
    private String serviceName;
    //租户id
    private Long tenantId;
    //租户名称
    private String tenantName;

    @Override
    public String toString() {
        return "ResourceUseRespVO{" +
                "name='" + name + '\'' +
                ", isPublish='" + isPublish + '\'' +
                ", appType='" + appType + '\'' +
                ", projectId=" + projectId +
                ", projectName='" + projectName + '\'' +
                ", flowId=" + flowId +
                ", flowName='" + flowName + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ResourceUseRespVO that = (ResourceUseRespVO) o;
        return Objects.equals(name, that.name) &&
                Objects.equals(isPublish, that.isPublish) &&
                Objects.equals(appType, that.appType) &&
                Objects.equals(projectId, that.projectId) &&
                Objects.equals(projectName, that.projectName) &&
                Objects.equals(flowId, that.flowId) &&
                Objects.equals(flowName, that.flowName) ;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, isPublish, appType, projectId, projectName, flowId, flowName);
    }
}
