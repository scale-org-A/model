package com.ikas.ai.resourcecenter.module.mete.model.dto;

import com.ikas.ai.common.model.base.PageInfo;
import com.ikas.ai.resourcecenter.config.basic.EditGroup;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * @desc: 测点导入文件查询DTO
 * @author: wx
 * @date: 2023/7/7 17:00
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointImportQueryDTO extends PageInfo {

    @NotNull(message = "上传记录ID不能为空")
    private Long uploadId;

    private String name;

    /**
     * 状态：0处理中、1成功、2失败
     */
    private Integer processState;

}
