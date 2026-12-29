package com.ikas.ai.resourcecenter.module.mete.model;

import lombok.Getter;
import lombok.Setter;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/8/15 17:31
 * @version: V1.0
 */
@Getter
@Setter
public class APIAccessResult<T> {

    private Integer code;

    private String msg;

    private T data;

}
