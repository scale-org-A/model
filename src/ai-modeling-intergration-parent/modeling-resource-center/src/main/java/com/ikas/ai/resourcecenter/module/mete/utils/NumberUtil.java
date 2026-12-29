package com.ikas.ai.resourcecenter.module.mete.utils;

import com.ikas.ai.common.utils.StringUtil;

import java.math.BigDecimal;

/**
 * @Classname NumberUtil
 * @Description TODO
 * @Version 1.0.0
 * @Date 2023/7/27 18:19
 * @Created by chen.junhong
 */
public class NumberUtil {

    /**
     * 判断str是否可用于计算
     * @param str
     * @return
     */
    public static boolean isCanCalculate(String str){
        if (StringUtil.isBlank(str)){
            return false;
        }
        try {
            new BigDecimal(str);
        }catch (Exception e){
            return false;
        }
        return true;
    }

}
