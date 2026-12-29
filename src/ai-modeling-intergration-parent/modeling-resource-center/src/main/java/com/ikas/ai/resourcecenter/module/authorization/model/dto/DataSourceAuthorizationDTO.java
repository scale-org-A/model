package com.ikas.ai.resourcecenter.module.authorization.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataSourceAuthorizationDTO implements Serializable {

    //数据源id
    @NotNull(message = "主键必需")
    private Long objectId;
    //数据源集合
    private List<DataBaseModelDTO> dataList;
}
