package com.ikas.ai.resourcecenter.module.mete.model.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/8/1 13:56
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointDataVO {

    /**
     * 时间
     */
    private List<Object> time;

    /**
     * 数据
     */
    private List<Object> data;

    /**
     * 偏移量（-1表示已经没数据了）
     */
    private long offset;

    /**
     * 连接缓存key
     */
    private Long connCacheKey;

    /**
     * 时间间隔
     */
    private Integer interval;

    /**
     * 结果数据
     */
    private Map<Object, Object> result;

}
