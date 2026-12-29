package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.enums.DataTypeEnum;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.ColumnTypeDTO;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author: xu.yi
 * @create time: 2024/1/29
 * @Description: 分组汇总组件类型推断
 * 状态：完成
 * 推断结果：部分支持，包含列转行（去重）或列转行两者之一时不支持
 */
@Component
public class GroupCollectTypeInfer implements TypeInfer {
    // 近似去重统计
    private final String APPROX_COUNT_DISTINCT = "approx_count_distinct";
    // 算数平均
    private final String AVG = "avg";
    // 四分位数
    private final String QUARTILES = "quartiles";
    // 列转行
    private final String COLLECT_LIST = "collect_list";
    // 列转行（去重）
    private final String COLLECT_SET = "collect_set";
    // 数量
    private final String COUNT = "count";
    // 首记录值
    private final String FIRST = "first";
    // 尾记录值
    private final String LAST = "last";
    // 峰度
    private final String KURTOSIS = "kurtosis";
    // 最大值
    private final String MAX = "max";
    // 最小值
    private final String MIN = "min";
    // 均值
    private final String MEAN = "mean";
    // 偏度
    private final String SKEWNESS = "skewness";
    // 组中样本标准偏差
    private final String STDDEV = "stddev";
    // 组样本标准偏差
    private final String STDDEV_SAMP = "stddev_samp";
    // 组总体标准偏差
    private final String STDDEV_POP = "stddev_pop";
    // 求和
    private final String SUM = "sum";
    // 方差
    private final String VARIANCE = "variance";
    // 样本方差
    private final String VAR_SAMP = "var_samp";
    // 总体方差
    private final String VAR_POP = "var_pop";

    /**
     * 处理类型推断请求，根据预先的节点类型进行推断，并返回类型列表结果
     * 类型列表包含
     * 1、分组列及其对应的类型
     * 2、列方法及对应的类型
     *
     * @param preNodeType 预先的节点类型
     * @return 类型推断结果
     */
    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        CommonTypeInferRespDTO commonTypeInferRespDTO = new CommonTypeInferRespDTO();
        List<ColumnTypeDTO> list = new ArrayList<>();

        Map<String, String> commonInputColumnTypeMap = getCommonInputColumnTypeMap(preNodeType);
        String[] groupCols = getParamValue(preNodeType, "group_cols").split(",");
        for (String groupCol : groupCols) {
            list.add(new ColumnTypeDTO(groupCol,commonInputColumnTypeMap.get(groupCol)));
        }

        JSONObject colMethodDict = JSON.parseObject(getParamValue(preNodeType, "col_method_dict"));
        for (Map.Entry<String, Object> entry : colMethodDict.entrySet()) {
            String key = entry.getKey();
            JSONArray array = (JSONArray) entry.getValue();
            Set<String> set = new HashSet<>(array.toJavaList(String.class));
            set.forEach(item -> {
                switch (item) {
                    case APPROX_COUNT_DISTINCT:
                        list.add(new ColumnTypeDTO(key+"_"+item, DataTypeEnum.INT.getCode()));
                        break;
                    case QUARTILES:
                        list.add(new ColumnTypeDTO(key+"_"+item, DataTypeEnum.STRING.getCode()));
                        break;
                    case COLLECT_LIST:
                        list.add(new ColumnTypeDTO(key+"_"+item, DataTypeEnum.STRING.getCode()));
                        break;
                    case COLLECT_SET:
                        list.add(new ColumnTypeDTO(key+"_"+item, DataTypeEnum.STRING.getCode()));
                        break;
                    case COUNT:
                        list.add(new ColumnTypeDTO(key+"_"+item, DataTypeEnum.INT.getCode()));
                        break;
                    case AVG:
                    case FIRST:
                    case LAST:
                    case KURTOSIS:
                    case MAX:
                    case MIN:
                    case MEAN:
                    case SKEWNESS:
                    case STDDEV:
                    case STDDEV_SAMP:
                    case STDDEV_POP:
                    case SUM:
                    case VARIANCE:
                    case VAR_SAMP:
                    case VAR_POP:
                        list.add(new ColumnTypeDTO(key+"_"+item, DataTypeEnum.DOUBLE.getCode()));
                        break;
                    default:
                        throw new RuntimeException("不支持的列方法");

            }
            });
        }

        commonTypeInferRespDTO.put(DATA_FRAME_NAME, list);
        return commonTypeInferRespDTO;
    }

    @Override
    public NodeType type() {
        return NodeType.GROUP_COLLECT;
    }
}