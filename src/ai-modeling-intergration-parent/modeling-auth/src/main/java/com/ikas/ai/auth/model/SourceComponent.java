package com.ikas.ai.auth.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 算法节点类型
 * </p>
 *
 * @author wuyf
 * @since 2023-07-07
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_model_proc_node_type")
public class SourceComponent implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("description")
    private String compName;

    @TableField("type_name")
    private String compDesc;

    @TableField("function_desc")
    private String compFuncDesc;

    private Date createTime;
}
