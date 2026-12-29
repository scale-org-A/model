package com.ikas.ai.server.module.flow.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import lombok.Data;

import java.util.Date;
import java.util.Objects;

/**
 * @Description: 流程节点执行实例
 * @Author: qi.yilai
 * @Date: 2022/8/17 15:33
 * @Version: 1.0.0
 **/
@Data
@TableName("t_model_proc_node_exec")
public class ModelProcNodeExec {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 流程实例id
     */
    private Long modelProcInstanceId;

    /**
     * 流程id
     */
    private Long modelProcDefId;

    /**
     * 流程节点id
     */
    private Long modelProcNodeId;

    private Byte type;

    /**
     * 应用类型 （1= 批处理， 2=流处理, 3=同步处理）
     */
    private Byte appType;

    private Date startTime;

    private Date endTime;

    /**
     * 0=新建 1=准备就绪 2= 开始执行 3=已调用 4=成功 5=失败
     */
    private Integer status;

    private String result;

    private String resultCollections;

    private String inputData;

    private String outputData;

    private String exceptionMsg;

    private String collectionColumnMap;

    private String columnType;

    private String props;

    private String routes;

    public boolean isExecuting() {
        return Objects.equals(status, AlgorithmNodeStatus.CREATED.getStatus()) || Objects.equals(status, AlgorithmNodeStatus.READY.getStatus())
                || Objects.equals(status, AlgorithmNodeStatus.STARTING.getStatus()) || Objects.equals(status, AlgorithmNodeStatus.INVOKED.getStatus());
    }
}
