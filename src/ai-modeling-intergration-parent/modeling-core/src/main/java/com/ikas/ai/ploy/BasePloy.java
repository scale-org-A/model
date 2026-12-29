package com.ikas.ai.ploy;

import com.ikas.ai.enums.BaseEnum;

/**
 * 基础策略接口
 *
 * @author lv.yi
 */
public interface BasePloy<E extends BaseEnum<?, ?>> {

    /**
     * key
     *
     * @return E
     */
    E key();
}
