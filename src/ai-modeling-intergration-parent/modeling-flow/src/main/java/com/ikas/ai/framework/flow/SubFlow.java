package com.ikas.ai.framework.flow;

import com.ikas.ai.framework.node.ChainNode;

/**
 * @Description: 子流程接口
 * @Author: qi.yilai
 * @Date: 2023/7/11 21:36
 * @Version: 1.0.0
 **/
public interface SubFlow extends Flow {

    void setOwner(Flow flow);

    Flow getOwner();

    void setOwnerChainNode(ChainNode chainNode);

    ChainNode getOwnerChainNode();

    void clear();
}
