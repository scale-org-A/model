package com.ikas.ai.resourcecenter.module.mete.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

/**
 * @author: wang.qining
 * @date: 2023/7/10 16:36
 */
@Data
public class MeteCrossLineDataVo {
    private String Date;
    private String meteName;
    private String unit;
    private String currentValue;
    private String crossLineType;
    @TableField("value_l")
    private String valueL;

    @TableField("value_ll")
    private String valueLL;

    @TableField("value_h")
    private String valueH;

    @TableField("value_hh")
    private String valueHH;
}
