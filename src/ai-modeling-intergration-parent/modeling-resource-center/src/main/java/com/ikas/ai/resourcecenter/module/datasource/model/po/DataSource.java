package com.ikas.ai.resourcecenter.module.datasource.model.po;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import lombok.Data;

@Data
@TableName(value = "t_data_source")
public class DataSource extends BaseEntity<Long, DataSource> {

    /**
     * 数据源名称
     */
    private String name;

    /**
     * 数据源类型
     */
    private DataSourceTypeEnum type;

    /**
     * 数据源子类型 根据数据源类型 往下细分
     */
    private String subType;

    /**
     * 连接状态：0异常,1正常
     */
    private Integer linkState;

    /**
     * 使用状态：1启用,0禁用
     */
    private Integer useState;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 扩展字段：比如目录类型这里放文件数量
     */
    private String extend;

    /**
     * 数据源配置信息
     */
    private String config;

    /**
     * 判断是否为创建者 只用于页面输出 不进行持久化
     */

    @TableField(exist = false)
    private Boolean isCreater;

    /**
     * presto数据源查询时需要传入catalog参数，不进行持久化
     */
    @TableField(exist = false)
    private String catalog;


    public String getCatalog(){
        if (DataSourceTypeEnum.JDBC.equals(type) && StrUtil.equalsIgnoreCase(subType, "PRESTO") && StrUtil.isNotBlank(config)){
            catalog = JSONObject.parseObject(config).getString("catalogName");
        }
        return catalog;
    }


}