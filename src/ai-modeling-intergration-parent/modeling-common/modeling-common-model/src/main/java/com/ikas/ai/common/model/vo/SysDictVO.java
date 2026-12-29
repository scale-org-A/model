package com.ikas.ai.common.model.vo;

import com.ikas.ai.common.model.SysDict;
import com.ikas.ai.common.model.SysDictItem;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 前端视图
 */
@Data
@SuperBuilder
@Accessors(chain = true)
public class SysDictVO extends SysDict {

    //选项集合
    private List<SysDictItem> list;
}
