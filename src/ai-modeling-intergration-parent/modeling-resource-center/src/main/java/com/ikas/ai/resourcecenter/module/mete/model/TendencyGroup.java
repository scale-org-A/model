package com.ikas.ai.resourcecenter.module.mete.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;

/**
 * @author: wang.qining
 * @date: 2023/6/28 13:58
 */
@Data
@TableName("t_mete_tendency_group")
public class TendencyGroup extends BaseEntity<Long, TendencyGroup> {
    private String groupName;
    private String meteIds;

    private Long plantStationId;
}
