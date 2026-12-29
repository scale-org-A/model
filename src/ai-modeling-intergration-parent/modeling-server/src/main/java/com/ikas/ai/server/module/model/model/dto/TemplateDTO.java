package com.ikas.ai.server.module.model.model.dto;

import com.ikas.ai.common.model.dto.TemplateNodeDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * @author: xu.yi
 * @create time: 2023/10/18
 * @Description: TODO
 */
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class TemplateDTO {



    /**
     * 模板内具体流程内容
     */
    String content;

    /**
     * 传入NodeType字段
     */
    List<TemplateNodeDto> nodeType;
}