package com.ikas.ai.server.module.model.enums;

import com.ikas.ai.enums.BaseEnum;
import com.ikas.ai.server.module.model.model.ModelApp;
import lombok.AllArgsConstructor;

/**
 * 模型应用状态枚举
 *
 * @author lv.yi
 */
@AllArgsConstructor
public enum ModelAppStatusEnum implements BaseEnum<ModelAppStatusEnum, Integer> {

    /**
     * 未运行
     */
    NOT_RUN(1, "未运行"),

    /**
     * 运行中
     */
    RUNNING(2, "运行中"),

    /**
     * 运行成功
     */
    SUCCESS(3, "运行成功"),

    /**
     * 运行失败
     */
    ERROR(4, "运行失败"),

    ;

    private final int code;
    private final String name;

    /**
     * 根据状态获取当前枚举对应状态
     *
     * @param status - com.ikas.ai.framework.enums.FlowStatus
     * @return 对应枚举
     */
    public static ModelAppStatusEnum flowRunStatus(ModelApp app, Integer status) {
        if (app.getStatus() == ModelAppStatusEnum.NOT_RUN.code()) {
            // 已经取消了
            return  ModelAppStatusEnum.NOT_RUN;
        } else {
            return status == 3 ? SUCCESS : ERROR;
        }
    }


    /**
     * 唯一编码
     *
     * @return T 泛型对象
     * @author ly
     */
    @Override
    public Integer code() {
        return code;
    }

    /**
     * 描述
     *
     * @return 描述
     * @author ly
     */
    @Override
    public String desc() {
        return name;
    }
}
