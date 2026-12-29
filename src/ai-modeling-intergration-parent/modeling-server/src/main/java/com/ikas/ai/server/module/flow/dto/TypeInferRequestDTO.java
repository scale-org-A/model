package com.ikas.ai.server.module.flow.dto;

import com.alibaba.fastjson.JSONArray;
import lombok.Data;

import java.util.List;

/**
 * @Description: 类型推导请求参数
 * @Author: qi.yilai
 * @Date: 2023/10/19 17:55
 * @Version: 1.0.0
 **/
@Data
public class TypeInferRequestDTO {

    /**
     * 当前节点
     */
    private String currentNodeType;

    /**
     * 节点配置
     */
    private JSONArray nodeConfig;

    /**
     * 前置节点类型
     */
    private List<TypeItem> preNodeTypes;

    /**
     * 输出标记
     */
    private List<String> outMarks;

    @Data
    public static class TypeItem {

        private String inMark;

        private List<ColumnTypeDTO> columns;
    }
}
