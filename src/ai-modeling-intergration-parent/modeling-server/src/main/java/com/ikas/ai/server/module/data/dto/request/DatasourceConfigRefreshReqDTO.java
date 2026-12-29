package com.ikas.ai.server.module.data.dto.request;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 数据源配置表刷新的请求参数
 */
@Data
public class DatasourceConfigRefreshReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "数据源配置ID不能为空")
    private Long dataSourceConfigId;

    /**
     * 0 是全量 1是断点续传
     */
    private Integer type=0;
}
