package com.ikas.ai.server.module.flow.model;

import com.ikas.ai.server.module.data.entity.DataSetStore;
import com.ikas.ai.server.module.data.entity.DatasourceConfig;
import com.ikas.ai.server.module.data.service.ploy.DsPloy;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataSourceObject implements Serializable {

    private DatasourceConfig config;

    private DsPloy ploy;

    private DataSetStore dataSetStore;

}
