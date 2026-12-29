package com.ikas.ai.server.module.flow.service;

import com.clearspring.analytics.util.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.data.enums.CHDataTypeEnum;
import com.ikas.ai.server.module.data.service.ClickHouseService;
import com.ikas.ai.server.module.flow.dto.ColumnTypeDTO;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRespDTO;
import com.ikas.ai.server.module.flow.enums.CHDataType2PythonTypeEnum;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Description: 类型推导
 * @Author: qi.yilai
 * @Date: 2023/10/19 16:11
 * @Version: 1.0.0
 **/
@Service
public class TypeInferService implements InitializingBean, ApplicationContextAware {
    /**
     * clickhouse列可能允许为空，eg : Nullable(Float64)
     */
    private static Pattern COLUMN_TYPE_PATTERN = Pattern.compile("Nullable\\((.+)\\)");
    /**
     * 匹配精度的正则表达式
     */
    private static Pattern COLUMN_PRECISION_PATTERN = Pattern.compile("(.+)\\(.+\\)");

    private Map<NodeType, TypeInfer> typeTypeInferMap = Maps.newHashMap();
    private ApplicationContext applicationContext;

    @Resource
    private ClickHouseService clickHouseService;

    public TypeInferRespDTO inferReadData(String tableName) {
        List<ColumnTypeDTO> columnTypes = Lists.newArrayList();

        List<HashMap<String, String>> columns = clickHouseService.desc(tableName);
        columns.stream().forEach(map -> {
            String columnName = map.get("name");
            String type = getColumn(map.get("type"));
            if (!columnName.equals("id")) {
                CHDataType2PythonTypeEnum toType = CHDataType2PythonTypeEnum.ofType(CHDataTypeEnum.valueOf(type));
                ColumnTypeDTO columnType = new ColumnTypeDTO();
                columnType.setType(toType.getTo().getCode());
                columnType.setColumnName(columnName);

                columnTypes.add(columnType);
            }
        });
        TypeInferRespDTO typeInferRespDTO = new TypeInferRespDTO();
        typeInferRespDTO.setColumns(columnTypes);
        return typeInferRespDTO;
    }

    private String getColumn(String columnName) {
        Matcher matcher = COLUMN_TYPE_PATTERN.matcher(columnName);
        if (matcher.matches()) {
            columnName = matcher.group(1);
        }
        matcher = COLUMN_PRECISION_PATTERN.matcher(columnName);
        if (matcher.matches()) {
            return matcher.group(1);
        } else {
            return columnName;
        }
    }

    /**
     * 推导当前节点字段和类型
     *
     * @param preNodeType
     * @return
     */
    public CommonTypeInferRespDTO typeInferForNode(TypeInferRequestDTO preNodeType) {
        NodeType nodeType = NodeType.of(preNodeType.getCurrentNodeType());
        TypeInfer typeInfer = typeTypeInferMap.get(nodeType);
        if (Objects.isNull(typeInfer)) {
            return CommonTypeInferRespDTO.NOT_SUPPORT;
        } else {
            return typeInfer.handleTypeInfer(preNodeType);
        }
    }

    @Override
    public void afterPropertiesSet() {
        Collection<TypeInfer> typeInfers = applicationContext.getBeansOfType(TypeInfer.class).values();
        typeInfers.stream().forEach(typeInfer -> {
            typeTypeInferMap.put(typeInfer.type(), typeInfer);
        });
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
