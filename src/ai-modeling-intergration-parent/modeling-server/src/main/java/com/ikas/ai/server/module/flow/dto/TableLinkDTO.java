package com.ikas.ai.server.module.flow.dto;

import com.ikas.ai.common.model.BinaryTuple;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @Description: 表之间的关联关系
 * @Author: qi.yilai
 * @Date: 2023/9/4 15:39
 * @Version: 1.0.0
 **/
@Data
@Builder
public class TableLinkDTO {

    private String link;

    private String leftTable;

    private String rightTable;

    private List<BinaryTuple<String, String>> metaData;
}
