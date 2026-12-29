package com.ikas.ai.server.module.flow.service.typeInfer.impl;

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
 * @create time: 2024/1/22
 * @Description: 数据合并（横向合并）组件类型推断
 * 状态：完成
 * 推断结果：支持
 */
@Component
public class DataMergeTypeInfer implements TypeInfer {
    /**
     * 方法首先获取两个输入表的字段类型，然后确定左表和右表的选择字段。
     * 接着，方法确定左表和右表的若干连接字段并加入结果集。若某连接字段的左表字段名称和右表连接字段相同，则将其加入结果集，类型为相同类型或者string。否则将两者分别加入结果集。特殊情况，若字段在左右表中都存在，则来自左表的以后缀_x结尾，来自右表的以后缀_y结尾。
     * 最后，方法将左表和右表的选择字段不在当前结果集中的字段加入结果集。特殊情况，若两个字段都在左右表中都存在，则来自左表的以后缀_x结尾，来自右表的以后缀_y结尾。该方法返回推断后的结果集。
     * @param preNodeType
     * @return
     */
    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        CommonTypeInferRespDTO commonTypeInferRespDTO = new CommonTypeInferRespDTO();
        List<ColumnTypeDTO> list = new ArrayList<>();
        // 0、获取两个输入表的字段类型,确定左表和右表的选择字段
        List<TypeInferRequestDTO.TypeItem> preTypes = preNodeType.getPreNodeTypes();
        if (preTypes.size() != 2) {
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

        Set<String> leftTableSelectColumns = new HashSet<>();
        Set<String> rightTableSelectColumns = new HashSet<>();
        leftTableSelectColumns.addAll(Arrays.asList(getParamValue(preNodeType, "left_table_select_columns").split(",")));
        rightTableSelectColumns.addAll(Arrays.asList(getParamValue(preNodeType, "right_table_select_columns").split(",")));


        // 2.确定左表和右表的若干连接字段并加入结果集
        // 若某连接字段的左表字段名称和右表连接字段相同，则将其加入结果集，类型：若两者字段类型相同，则为该相同类型，否则为string
        // 否则将两者分别加入结果集。特殊情况，若字段在左右表中都存在，则来自左表的以后缀_x结尾，来自右表的以后缀_y结尾
        Set<String> leftVisited = new HashSet<>();
        Set<String> rightVisited = new HashSet<>();
        String[] leftOn = getParamValue(preNodeType, "left_on").split(",");
        String[] rightOn = getParamValue(preNodeType, "right_on").split(",");
        for(int i = 0 ; i < leftOn.length ; i++) {
            if (leftColumns.get(leftOn[i]) != null && rightColumns.get(rightOn[i]) != null) {
                if (leftOn[i].equals(rightOn[i])) {
                    list.add(new ColumnTypeDTO(leftOn[i], leftColumns.get(leftOn[i]).equals(rightColumns.get(rightOn[i]))?leftColumns.get(leftOn[i]): DataTypeEnum.STRING.getCode()));
                    leftVisited.add(leftOn[i]);
                    rightVisited.add(rightOn[i]);
                } else {
                    list.add(new ColumnTypeDTO(rightTableSelectColumns.contains(leftOn[i])?(leftOn[i]+"_x"):leftOn[i], leftColumns.get(leftOn[i])));
                    leftVisited.add(leftOn[i]);
                    list.add(new ColumnTypeDTO(leftTableSelectColumns.contains(rightOn[i])?(rightOn[i]+"_y"):rightOn[i], rightColumns.get(rightOn[i])));
                    rightVisited.add(rightOn[i]);
                }
            } else if (leftColumns.get(rightOn[i]) != null && rightColumns.get(leftOn[i]) != null) {
                // leftColumns 不一定是左表，也可能是右表，rightColumns不一定是右表，也可能是左表
                if (leftOn[i].equals(rightOn[i])) {
                    list.add(new ColumnTypeDTO(leftOn[i], rightColumns.get(leftOn[i]).equals(leftColumns.get(rightOn[i])) ? rightColumns.get(leftOn[i]) : DataTypeEnum.STRING.getCode()));
                    leftVisited.add(leftOn[i]);
                    rightVisited.add(rightOn[i]);
                } else {
                    list.add(new ColumnTypeDTO(rightTableSelectColumns.contains(leftOn[i]) ? (leftOn[i]+"_x") : leftOn[i], rightColumns.get(leftOn[i])));
                    leftVisited.add(leftOn[i]);
                    list.add(new ColumnTypeDTO(leftTableSelectColumns.contains(rightOn[i]) ? (rightOn[i]+"_y") : rightOn[i], leftColumns.get(rightOn[i])));
                    rightVisited.add(rightOn[i]);
                }
            } else {
                throw new BusinessException("连接字段不存在");
            }
        }

        // 2、将左表和右表的选择字段不在当前结果集中的字段加入结果集。特殊情况，若两个字段都在左右表中都存在，则来自左表的以后缀_x结尾，来自右表的以后缀_y结尾
        leftTableSelectColumns.stream().forEach(item -> {
            if(!leftVisited.contains(item)) {
                list.add(new ColumnTypeDTO(rightTableSelectColumns.contains(item) ? (item+"_x") : item, leftColumns.containsKey(item) ? leftColumns.get(item) : rightColumns.get(item)));
            }
        });
        rightTableSelectColumns.stream().forEach(item -> {
            if(!rightVisited.contains(item)) {
                list.add(new ColumnTypeDTO(leftTableSelectColumns.contains(item) ? (item+"_y") : item, rightColumns.containsKey(item) ? rightColumns.get(item) : leftColumns.get(item)));
            }
        });

        commonTypeInferRespDTO.put(DATA_FRAME_NAME, list);
        return commonTypeInferRespDTO;
    }

    @Override
    public NodeType type() {
        return NodeType.DATA_MERGE;
    }
}