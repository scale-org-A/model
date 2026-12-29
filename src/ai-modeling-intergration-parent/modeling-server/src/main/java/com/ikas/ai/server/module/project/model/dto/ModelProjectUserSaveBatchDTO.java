package com.ikas.ai.server.module.project.model.dto;


import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 *
 */
@Data
public class ModelProjectUserSaveBatchDTO {

    //工程ID
    @NotNull(message = "工程ID不能为空")
    private Long modelProjectId;


    private List<ModelProjectUserSaveDTO> userList;
}
