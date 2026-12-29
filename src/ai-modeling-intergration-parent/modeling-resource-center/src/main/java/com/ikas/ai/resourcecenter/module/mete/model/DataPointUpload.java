package com.ikas.ai.resourcecenter.module.mete.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * @desc: 测点数据上传表
 * @author: wx
 * @date: 2023/7/7 17:00
 * @version: V1.0
 */
@Getter
@Setter
@TableName("t_mete_upload")
public class DataPointUpload extends BaseEntity<Long, DataPointUpload> {

    /**
     * 数据名称
     */
    @TableField(value = "`name`")
    private String name;

    /**
     * 数据源主键
     */
    private Long datasourceId;

    /**
     * 数据库名称
     */
    private String databaseName;

    /**
     * 数据描述
     */
    @TableField(value = "`desc`")
    private String desc;

    /**
     * 主机IP
     */
    private String host;

    /**
     * 主机端口
     */
    private int port;

    /**
     * 账号
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 状态：0上传中、1成功、2失败
     */
    private Integer uploadState;

    /**
     * 状态：0处理中、1成功、2失败、3已取消
     */
    private Integer processState;

    /**
     * 状态：0无效、1有效、2删除
     */
    private Integer state;

}
