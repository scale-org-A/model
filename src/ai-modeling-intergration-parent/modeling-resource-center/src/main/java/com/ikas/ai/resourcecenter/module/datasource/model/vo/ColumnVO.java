package com.ikas.ai.resourcecenter.module.datasource.model.vo;

import com.ikas.ai.resourcecenter.module.datasource.enums.TableColTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * @desc: 列信息 VO
 * @author: wx
 * @date: 2024/4/15 17:40
 * @version: V1.0
 */
@Getter
@Setter
@AllArgsConstructor
public class ColumnVO {

    private String name;

    private TableColTypeEnum type;

    /**
     * 具体类型：参考java.sql.Types
     */
    private String typeName;

}
