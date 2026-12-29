package com.ikas.ai.framework.enums;

/**
 * @Description: 算法节点状态
 * @Author: qi.yilai
 * @Date: 2022/8/11 10:58
 * @Version: 1.0.0
 **/
public enum AlgorithmNodeStatus {

    /**
     *  1 ~5 流程运行过程中，节点运行状态
     */
    CREATED(0, "created"),

    READY(1, "ready"),

    STARTING(2, "starting"),

    INVOKED(3, "invoked"),

    SUCCESS(4, "success"),

    FAILURE(5, "failure"),

    /**
     *  6 ~ n 属于页面配置状态
     */
    NOT_CONFIG(6, "notConfig"),

    RESET(7, "reset"),

    CONFIGED(8, "configed"),

    UPDATED(9, "updated");

    private Integer status;

    private String code;

    AlgorithmNodeStatus(Integer status, String code) {
        this.status = status;
        this.code = code;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public static AlgorithmNodeStatus of(Integer status) {
        for (AlgorithmNodeStatus algorithmNodeStatus : values()) {
            if (algorithmNodeStatus.getStatus() == status) {
                return algorithmNodeStatus;
            }
        }
        return null;
    }
}
