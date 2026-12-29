package com.ikas.ai.resourcecenter.module.mete.model.dto;

import com.ikas.ai.common.model.base.PageInfo;
import lombok.Getter;
import lombok.Setter;

/**
 * @desc: 测点数据上传DTO
 * @author: wx
 * @date: 2023/7/7 17:00
 * @version: V1.0
 */
@Getter
@Setter
public class PlantStationQueryDTO extends PageInfo {

    private String name;

    private String type;

}
