package com.ikas.ai.resourcecenter.module.mete.model.vo;

import com.github.pagehelper.PageInfo;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/8/1 13:56
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointHistoryVO {

    private List<String> title;

    /**
     * 越界数据 时间,value,type
     */
    private PageInfo<List<Object>> data;

}
