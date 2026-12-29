package com.ikas.ai.resourcecenter.module.mete.model.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/26 10:23
 * @version: V1.0
 */
@Getter
@Setter
public class DiskSpaceInfoVO {

    private String filesystem;

    private String size;

    private String used;

    private String available;

    private String usageRate;

    private String mountedOn;
}
