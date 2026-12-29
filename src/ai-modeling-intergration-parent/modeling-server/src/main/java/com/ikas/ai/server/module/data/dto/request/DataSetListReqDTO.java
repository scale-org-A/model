package com.ikas.ai.server.module.data.dto.request;

import lombok.Data;

import java.io.Serializable;
/**
 * 数据集表
 */
@Data
public class DataSetListReqDTO implements Serializable {
	private static final long serialVersionUID = 1L;
        
    //数据集文件地址
    private String dataFile;
        
    //数据集名称
    private String name;

    //数据集类型
    private String type;
        
    //工程ID
    private Long modelProjectId;
        
    private Long datasourceConfigId;
                
    private String creator;
    
}
