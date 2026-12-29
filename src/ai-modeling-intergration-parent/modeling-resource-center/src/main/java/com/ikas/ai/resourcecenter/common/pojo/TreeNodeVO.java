package com.ikas.ai.resourcecenter.common.pojo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @desc: 树节点
 * @author: wx
 * @date: 2024/1/5 14:31
 * @version: V1.0
 */
@Getter
@Setter
@AllArgsConstructor
public class TreeNodeVO {

    private final String id;
    private final String code;
    private final String name;
    private final String type;
    private final List<TreeNodeVO> nodes;

    public void addNode(TreeNodeVO vo) {
        nodes.add(vo);
    }
}
