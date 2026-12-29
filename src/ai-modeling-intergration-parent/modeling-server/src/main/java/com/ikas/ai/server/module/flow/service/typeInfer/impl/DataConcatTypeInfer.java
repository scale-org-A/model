package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.enums.DataTypeEnum;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.ColumnTypeDTO;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author: xu.yi
 * @create time: 2024/1/19
 * @Description: 数据拼接（纵向合并）组件类型推断
 * 状态：完成
 * 推断结果：支持
 */

@Component
public class DataConcatTypeInfer implements TypeInfer {
    private final String OUTER = "outer";
    private final String INNER = "inner";

    /**
     * 根据join参数的值，方法分别处理OUTER和INNER两种情况
     * 对于OUTER情况，考虑一个包含左右两个表所有选择列的并集。
     * 对于INNER情况，考虑一个包含左右两个表所有选择列的交集。
     * @param preNodeType
     * @return
     */
    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        CommonTypeInferRespDTO commonTypeInferRespDTO = new CommonTypeInferRespDTO();
        List<ColumnTypeDTO> list = new ArrayList<>();
        String join = getParamValue(preNodeType, "join");
        Set<String> leftTableSelectColumns = new HashSet<>();
        Set<String> rightTableSelectColumns = new HashSet<>();
        leftTableSelectColumns.addAll(Arrays.asList(getParamValue(preNodeType, "left_table_select_columns").split(",")));
        rightTableSelectColumns.addAll(Arrays.asList(getParamValue(preNodeType, "right_table_select_columns").split(",")));

        List<TypeInferRequestDTO.TypeItem> preTypes = preNodeType.getPreNodeTypes();
        if(preTypes.size()!=2) {
            throw new BusinessException("前置组件数量不对");
        }
        TypeInferRequestDTO.TypeItem left = preTypes.get(0);
        TypeInferRequestDTO.TypeItem right = preTypes.get(1);
        HashMap<String, String> leftColumns = new HashMap<>();
        HashMap<String, String> rightColumns = new HashMap<>();
        left.getColumns().stream().forEach(item -> {
            leftColumns.put(item.getColumnName(), item.getType());
        });
        right.getColumns().stream().forEach(item -> {
            rightColumns.put(item.getColumnName(), item.getType());
        });


        if(StringUtil.equals(join, OUTER)){
            Set<String> allColumns = new HashSet<>();
            allColumns.addAll(leftTableSelectColumns);
            allColumns.addAll(rightTableSelectColumns);

            for (String columnName : allColumns) {
                String t1 = leftColumns.get(columnName);
                String t2 = rightColumns.get(columnName);
                // 新建一个ColumnTypeDTO，columnName为columnName，type的值：如果t1和t2都不为null，则type为string，否则，如果为t1和t2中不为null的值
                if(t1!=null && t2!=null) {
                    ColumnTypeDTO columnTypeDTO = new ColumnTypeDTO(columnName, t1.equals(t2)?t1: DataTypeEnum.STRING.getCode());
                    list.add(columnTypeDTO);
                }else {
                    ColumnTypeDTO columnTypeDTO = new ColumnTypeDTO(columnName, t1!=null?t1:t2);
                    list.add(columnTypeDTO);
                }
            }
        }
        else if(StringUtil.equals(join,INNER)){
            Set<String> allColumns = new HashSet<>();
            allColumns.addAll(leftTableSelectColumns);
            allColumns.retainAll(rightTableSelectColumns);
            for (String columnName : allColumns) {
                String t1 = leftColumns.get(columnName);
                String t2 = rightColumns.get(columnName);
                ColumnTypeDTO columnTypeDTO = new ColumnTypeDTO(columnName, t1.equals(t2)?t1:DataTypeEnum.STRING.getCode());
                list.add(columnTypeDTO);
            }
        }
        else {
            throw new BusinessException("join参数错误");
        }
        commonTypeInferRespDTO.put(DATA_FRAME_NAME, list);
        return commonTypeInferRespDTO;
    }


    @Override
    public NodeType type() {
        return NodeType.DATA_CONCAT;
    }
}