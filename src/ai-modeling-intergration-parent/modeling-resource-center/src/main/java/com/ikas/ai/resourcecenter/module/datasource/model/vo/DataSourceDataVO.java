package com.ikas.ai.resourcecenter.module.datasource.model.vo;

import com.github.pagehelper.PageInfo;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/9/13 15:29
 * @version: V1.0
 */
@Getter
@Setter
public class DataSourceDataVO {

    private List<String> columns;

    private PageInfo<List<Object>> data;

}
