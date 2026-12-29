package com.ikas.ai.framework.converter;

/**
 * @Description: 上一个节点输出转换成输入参数
 * @Author: qi.yilai
 * @Date: 2022/8/13 18:25
 * @Version: 1.0.0
 **/
public interface Converter<R, I> {

    /**
     * 类型转换
     *
     * @param r
     * @return
     */
    I convert(R r);

    /**
     * 类型合并
     *
     * @param i
     * @param r
     * @return
     */
    I concat(I i, R r);
}
