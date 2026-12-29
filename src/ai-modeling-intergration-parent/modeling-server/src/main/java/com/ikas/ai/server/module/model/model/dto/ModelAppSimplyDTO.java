package com.ikas.ai.server.module.model.model.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

/**
 * @Description: 应用简要信息
 * @Author: qi.yilai
 * @Date: 2023/9/27 15:33
 * @Version: 1.0.0
 **/
@Data
public class ModelAppSimplyDTO {

    private Long id;

    /**
     * 流程信息
     */
    private String flow;

    private String execInfo;

    private String flowParam;
}
