package com.ikas.ai.resourcecenter.module.mete.utils;

import com.ikas.ai.resourcecenter.module.mete.model.Mete;

/**
 * @desc: 测点工具
 * @author: wx
 * @date: 2024/4/15 16:58
 * @version: V1.0
 */
public class DataPointUtil {

    /**
     * 获取测点关联表名称
     * @param mete
     * @return
     */
    public static String getTableName(Mete mete) {
        switch (mete.getSourceStrategy()) {
            case TABLE:
                return mete.getSourcePoint();
            default:
                return mete.getTableName();
        }
    }

    /**
     * 获取测点关联表数据字段
     * @param mete
     * @return
     */
    public static String getDataColumn(Mete mete) {
        switch (mete.getSourceStrategy()) {
            case COL:
                return mete.getSourcePoint();
            default:
                return mete.getColumnName();
        }
    }

}
