package com.ikas.ai.resourcecenter.module.template.model;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.ModelAuthorizeRangeDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * @author: xu.yi
 * @create time: 2023/8/3
 * @Description: TODO
 */
@TableName("t_template_project")
@Data
@SuperBuilder
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class TemplateProject extends BaseEntity<Long,TemplateProject> {
    /**
     * 名称
     */
    @TableField("name")
    String name;
    /**
     * 类型,指向 TemplateType
     */
    @TableField("type")
    Integer type;
    /**
     * 类型描述信息
     */
    @TableField("type_desc")
    String typeDesc;

    /**
     * 状态，指向TemplateStatus
     */
    @TableField(exist = false)
    Integer status;

    /**
     * 描述
     */
    @TableField("description")
    String description;

    /**
     * 来源,指向 TemplateFrom
     */
    @TableField(exist = false)
    Integer fromWhere;



    /**
     * 建模工程内共享
     */
    @TableField(value = "model_project_id")
    Long modelProjectId;

    /**
     * 模板内具体流程内容
     */
    @TableField(value = "content",updateStrategy = FieldStrategy.NEVER)
    String content;
    /**
     * 输出参数，json
     */
    @TableField(value = "output",updateStrategy = FieldStrategy.NEVER)
    String output;
    /**
     * 输入参数，json
     */
    @TableField(value = "input",updateStrategy = FieldStrategy.NEVER)
    String input;

    /**
     * 模板类型：0--子流程模板；1--主流程模板
     */
    @TableField(value = "is_main_flow_template",updateStrategy = FieldStrategy.NEVER)
    Integer isMainFlowTemplate;

    /**
     * 模型是否来自授权，0：否，1：是
     */
    @TableField(exist = false)
    Integer isAuthorize;

    @TableField(exist = false)
    List<ModelAuthorizeRangeDTO> templateAuthorizationRangeList;
}
