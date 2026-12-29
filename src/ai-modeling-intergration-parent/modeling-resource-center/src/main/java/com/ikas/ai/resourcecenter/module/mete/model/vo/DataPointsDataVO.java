package com.ikas.ai.resourcecenter.module.mete.model.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @desc: 多测点数据 VO
 * @author: wx
 * @date: 2023/8/3 17:13
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointsDataVO {

    /**
     * 多测点数据（第一列为时间，其他列为测点）
     */
    public List<List<Object>> items;

    /**
     * 偏移量（-1表示已经没数据了）
     */
    private long offset;

    /**
     * 连接缓存key
     */
    private Long connCacheKey;

    /**
     * 列数量（包含了TIME字段）
     */
    private int columns;

}
