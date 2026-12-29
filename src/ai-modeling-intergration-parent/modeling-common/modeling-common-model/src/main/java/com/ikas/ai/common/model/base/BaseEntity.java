package com.ikas.ai.common.model.base;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 实体类基类
 *
 * @author dbh
 */
@Data
@SuperBuilder
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public abstract class BaseEntity<T, M extends BaseEntity<T, ?>> implements Serializable {


    /**
     * 主键
     *
     * @TableId中可以决定主键的类型,不写会采取默认值,默认值可以在yml中配置 AUTO: 数据库ID自增
     * INPUT: 用户输入ID
     * ASSIGN_ID: 全局唯一雪花ID，Long类型的主键
     * ID_WORKER_STR: 字符串全局唯一ID
     * UUID: 全局唯一ID，UUID类型的主键
     * NONE: 该类型为未设置主键类型
     */
    //主键
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    protected T id;
    //创建人
    @TableField(value = "create_by", fill = FieldFill.INSERT)
    protected String createBy;
    //创建时间
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    protected Date createTime;
    //修改人
    @TableField(value = "update_by", fill = FieldFill.INSERT_UPDATE)
    protected String updateBy;
    //修改时间
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    protected Date updateTime;
    //租户ID
    @TableField(value = "tenant_id", fill = FieldFill.INSERT_UPDATE)
    protected Long tenantId;
    /**
     * 请求参数
     */
    @TableField(exist = false)
    private Map<String, Object> paramsMap = new HashMap<>();

}
