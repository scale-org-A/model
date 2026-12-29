package com.ikas.ai.resourcecenter.module.dataset.model.dto;

import com.ikas.ai.common.model.base.PageInfo;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/5 17:53
 * @version: V1.0
 */
@Getter
@Setter
@NoArgsConstructor
public class DataSetDTO extends PageInfo {
    //数据集名称
    private String name;
    //数据来源(数据集类型)
    private List<String> type;
}
