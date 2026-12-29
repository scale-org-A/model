package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class TreeNodeDTO {
    private Long id;
    private String name;
    private Integer type; // 0-文件夹，1-对比方案
    private List<TreeNodeDTO> children;

    private Integer analysisType; // 仅type=1时有效
    private Long plantStationId; // 厂站ID
    private String createBy;   // 创建时间
    private String createTime;   // 创建时间
    private String updateTime;   // 更新时间
    //x轴，多个逗号拼接
    private String columnX;
    //y轴，多个逗号拼接
    private String columnY;
    // 新增树形结构字段
    private Long parentId = 0L;   // 默认根目录
    private Integer nodeType; // 0-文件夹，1-对比方案
    private String path;          // 树路径
    private Boolean locked = false;
    private String lockedBy;
    private Integer sortOrder;
}