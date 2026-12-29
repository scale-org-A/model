package com.ikas.ai.resourcecenter.module.dataset.enums;

/**
 * @desc: 数据集类型枚举
 * @author: tanrenchao
 * @date: 2023/7/6 14:35
 * @version: V1.0
 */
public enum DataSetTypeEnum {
    //数据视图：数据库类型+数据视图创建
    dataView,
    //离线数据集：数据库类型+离线数据集创建
    offlineSet,
    //存档数据集：由建模中心流程执行过程中生成的数据集分享而来；在数据源管理页面中文件数据源、目录数据源中生成数据集而来
    archivedSet,
    // 文本数据集：由建模中心直接上传文件产生的数据集
    textSet,
    // 文件目录数据集：文件/目录类型数据集创建
    fileDirSet;
}
