package com.ikas.ai.server.module.flow.dto;

import com.ikas.ai.server.common.column.ColumnType;
import lombok.Data;

import java.util.List;

/**
 * @Description: kafka模板数据
 * @Author: qi.yilai
 * @Date: 2022/11/3 17:03
 * @Version: 1.0.0
 **/
@Data
public class KafkaTemplateDataDTO {

    private String content;

    private List<ColumnType> columnTypes;
}
