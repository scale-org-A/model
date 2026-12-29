package com.ikas.ai.enums;

/**
 * 文件存储路径枚举
 * @author dbh
 */
public enum FileOwnerEnum {

    USER_AVATAR("resources/user/avatar/"),
    //图表目录
    DATACHART("resources/image/datachart/"),
    //面板目录
    DASHBOARD("resources/image/dashboard/"),
    //数据集文件夹
    DATA_SOURCE("resources/data/source/"),
    //unity模型库文件夹
    UNITY_MODEL_LIBRARY("resources/model/library"),
    //模型缩略图
    COVER_IMG("resources/model/cover"),
    //unity场景文件夹
    UNITY_SCENE_LIBRARY("resources/scene/library"),
    //下文目录
    DOWNLOAD("resources/download/"),
    //导出目录
    EXPORT("resources/export/");

    private final String path;

    FileOwnerEnum(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}