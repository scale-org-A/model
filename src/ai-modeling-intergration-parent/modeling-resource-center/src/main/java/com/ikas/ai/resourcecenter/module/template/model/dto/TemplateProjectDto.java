package com.ikas.ai.resourcecenter.module.template.model.dto;

import com.ikas.ai.common.model.base.PageInfo;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author li.hexian
 */
@Data
@Accessors(chain = true)
@ToString
public class TemplateProjectDto extends PageInfo {
    /**
     * update操作时使用
     */
    Long id;
    /**
     * 名称
     */
    String name;
    /**
     * 类型,指向 TemplateType
     */
    Integer type;
    /**
     * 状态，指向TemplateStatus
     */
    Integer status;
    /**
     * 模板内具体流程内容
     */
    String content;
    /**
     * 所属分组ID
     */
    Long groupId;

    /**
     * 建模工程id
     */
    Long modelProjectId;

    /**
     * 输出参数，json
     */
    String output;
    /**
     * 输入参数，json
     */
    String input;
    /**
     * 描述
     */
    String description;
    /**
     * 传入NodeType字段
     */
    List<TemplateNodeDto> nodeType;
}
