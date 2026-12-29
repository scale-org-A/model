package com.ikas.ai.server.module.flow.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @Description: 变量设定验证验证列
 * @Author: qi.yilai
 * @Date: 2023/8/17 13:38
 * @Version: 1.0.0
 **/
@Data
@Builder
public class VariableSetRespDTO {

    private List<String> matcthColumns;

    private List<String> notMatchColumns;
}
