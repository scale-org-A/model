package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/8/3 11:38
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointDetailQueryDTO {

    /**
     * 测点ID
     */
    @NotEmpty(message = "测点ID不能为空")
    private List<Long> ids;

}
