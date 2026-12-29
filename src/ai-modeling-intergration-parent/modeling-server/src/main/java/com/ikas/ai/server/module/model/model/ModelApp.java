package com.ikas.ai.server.module.model.model;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 模型应用
 *
 * @author lv.yi
 */
@TableName(value = "t_model_app", autoResultMap = true)
@Data
public class ModelApp implements Serializable {
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 主键
     */
    @TableField(exist = false)
    private List<Long> ids;

    /**
     * 名称
     */
    private String name;

    /**
     * 描述
     */
    @TableField("`desc`")
    private String desc;

    /**
     * 应用类型
     */
    private Integer type;

    /**
     * 工程id
     */
    private Long projectId;

    /**
     * 工程名
     */
    @TableField(exist = false)
    private String projectName;

    /**
     * 流程id
     */
    private Long flowId;

    /**
     * 工程名
     */
    @TableField(exist = false)
    private String flowName;

    /**
     * 版本id
     */
    private Long versionId;

    /**
     * 运行状态 1: 未运行 2: 运行中 3: 运行成功 4: 运行失败
     */
    private Integer status;

    /**
     * 是否启用 默认为0
     *          批处理、流处理：0=未启动 1=已启动
     *          同步处理： 0= 禁用，1=已开放
     */
    private Integer enabled;

    /**
     * 创建人id
     */
    private Long creator;

    /**
     * 创建人名称
     */
    @TableField(exist = false)
    private String creatorName;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 上次运行时间
     */
    private Date lastRunTime;

    /**
     * 是否定时
     */
    private Integer isTimer;

    /**
     * 能否定时
     */
    private Integer canTimer;

    /**
     * UUID - appId
     */
    private String appId;

    /**
     * 定时信息
     */
    @TableField(typeHandler = FastjsonTypeHandler.class)
    private JSONObject timer;

    /**
     * 允许api调用
     */
    private Integer hasApi;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * tenantId
     */
    @TableField("tenant_id")
    private Long tenantId;

    /**
     * 资源配置json
     */
    @TableField("config_json")
    private String configJson;

    @TableField("mode")
    private String mode;

    @TableField("calc_type")
    private String calcType;

    /**
     * 试运行0，正式运行1
     */
    @TableField("is_official")
    private Boolean isOfficial;

    /**
     * 流处理与同步处理应用的结果字段信息：列名称、类型 json格式
     */
    @TableField("result_column_info")
    private String resultColumnInfo;

    /**
     * 流处理应用kafka输出组件配置信息
     * 可转换为List<NodeConfig>来访问配置属性
     */
    @TableField("kafka_output_node_config")
    private String kafkaOutputNodeConfig;

    /**
     * 关联的流程版本id
     */
    private Long linkVersionId;
}