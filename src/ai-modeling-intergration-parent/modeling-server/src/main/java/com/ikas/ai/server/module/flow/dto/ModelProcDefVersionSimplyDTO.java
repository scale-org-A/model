package com.ikas.ai.server.module.flow.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * @ClassName: ModelProcDefVersionSimplyDTO
 * @description: 流程版本简要信息
 * @author: qi.yilai
 * @create: 2024-12-30 14:35
 */
@Data
public class ModelProcDefVersionSimplyDTO {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String content;

    private String versionName;
}