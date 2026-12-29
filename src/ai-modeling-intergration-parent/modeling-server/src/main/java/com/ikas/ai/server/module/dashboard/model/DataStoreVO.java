package com.ikas.ai.server.module.dashboard.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class DataStoreVO implements Serializable {

    private FileInfo fileInfo;

    private DataSource dataSource;

    @Data
    public class FileInfo{
        private Long count;
        private String unit = "个";
        //大小 KBB/GB
        private String size;
    }

    @Data
    public class DataSource{

        private Long dsCount;
        private String dsUnit = "个";
        private Long tbCount;
        private String tbUnit = "张";
    }

}
