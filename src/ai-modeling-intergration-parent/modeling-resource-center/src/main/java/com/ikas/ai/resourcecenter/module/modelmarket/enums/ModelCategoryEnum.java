package com.ikas.ai.resourcecenter.module.modelmarket.enums;

/**
 * 模型类别
 */
public enum ModelCategoryEnum {

    //0：分类，1：回归，2：聚类，3：时序，4：关联
    CLASSIFICATION(0, "分类"),
    REGRESSION(1, "回归"),
    CLUSTERING(2, "聚类"),
    TIME_SERIES(3, "时序"),
    CORRELATION(4, "关联");

    private int modelCategory;

    private String name;

    public int getModelCategory() {
        return modelCategory;
    }

    public void setModelCategory(int modelCategory) {
        this.modelCategory = modelCategory;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    ModelCategoryEnum(int modelCategory, String name) {
        this.modelCategory = modelCategory;
        this.name = name;
    }

    public static ModelCategoryEnum of(int modelCategory) {
        for (ModelCategoryEnum modelAuditStatusEnum : values()) {
            if (modelAuditStatusEnum.getModelCategory() == modelCategory) {
                return modelAuditStatusEnum;
            }
        }
        return null;
    }

}
