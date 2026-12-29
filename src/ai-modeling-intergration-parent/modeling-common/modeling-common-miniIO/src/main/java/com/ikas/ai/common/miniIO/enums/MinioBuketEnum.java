package com.ikas.ai.common.miniIO.enums;

/**
 * @author: xu.yi
 * @create time: 2023/8/14
 * @Description: TODO
 */
public enum MinioBuketEnum {
    /**
     * 图片存储桶名称
     */
    IMAGE("backend-image-storage");
    String bucketName;

    MinioBuketEnum(String bucketName) {
        this.bucketName = bucketName;
    }

    public String getBucketName() {
        return bucketName;
    }
}

