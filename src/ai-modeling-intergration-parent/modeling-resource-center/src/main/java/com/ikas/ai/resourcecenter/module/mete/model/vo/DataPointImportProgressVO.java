package com.ikas.ai.resourcecenter.module.mete.model.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/23 11:42
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointImportProgressVO {

    private long total;

    private long succeed;

    private long failed;

}
