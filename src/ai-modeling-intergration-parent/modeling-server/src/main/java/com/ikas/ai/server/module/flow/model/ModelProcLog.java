package com.ikas.ai.server.module.flow.model;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Date;

/**
 * @Description: 流程日志
 * @Author: qi.yilai
 * @Date: 2022/8/22 18:16
 * @Version: 1.0.0
 **/
@TableName("t_model_proc_log_all")
@FieldNameConstants
@Data
public class ModelProcLog {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long modelProcInstanceId;

    private Long modelProcDefId;

    private Long modelProcNodeId;

    private Long modelProcNodeInstanceId;

    private Byte type;

    @Excel(name="日志消息",orderNum = "2")
    private String log;
    
    private String invokeParams;

    private String result;

    @Excel(name = "状态", replace = {"创建_0", "准备就绪_1", "开始_2", "成功_3", "失败_4", "暂停_5", "停止_6"},orderNum = "1")
    private Integer status;

    @Excel(name = "时间",orderNum = "0",format = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
