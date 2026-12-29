package com.ikas.ai.server.module.flow.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @Description: TdEngine超级表查询返回
 * @Author: qi.yilai
 * @Date: 2024/5/24 10:48
 * @Version: 1.0.0
 **/
@Data
@Builder
public class TDEngineSuperTableRespDTO {

    private List<String> timeColumns;

    private List<String> valueColumns;
}
