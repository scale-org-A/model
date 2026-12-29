package com.ikas.ai.server.module.flow.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.handler.ListStringHandler;
import lombok.Data;

import java.util.List;

/**
 * @author: xu.yi
 * @create time: 2024/1/8
 * @Description: 应用完成日志
 */
@TableName(value = "t_model_app_finish_log", autoResultMap = true)
@Data
public class AppFinishLog {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 0=创建，1=准备 2=开始执行，3=成功执行 4=执行失败，5=暂停，6=停止
     */
    private Integer status;

    private String errMsg;

    @TableField(typeHandler = ListStringHandler.class )
    private List<String> errorMsgDetails;
}