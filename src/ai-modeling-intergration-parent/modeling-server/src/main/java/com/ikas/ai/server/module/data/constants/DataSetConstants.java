package com.ikas.ai.server.module.data.constants;


/**
 * 数据集相关配置常量池
 *
 * @author hubowei
 */
public class DataSetConstants {

    public static final String ID = "id";

    public static final String DEL_FLAG = "_del_flag";

    /**
     * 表的最大行
     */
    public static final String CLICKHOUSE_MAX_ID_COLLECTION = "dataset:clickhouse:maxid:%s";

    /**
     * 数据集列
     */
    public static final String DATASET_CLICKHOUSE_COLUMNS = "dataset:clickhouse:columns:%s";

    /**
     * clickhouse集群名称
     */
    public static final String CLICK_HOUSE_CLUSTER_NAME = "cluster_ai_model";

    /**
     * 分布式表
     */
    public static final String DISTRIBUTE_TABLE_NAME = "%s_all";

    /**
     * 分布式表后缀
     */
    public static final String DISTRIBUTE_TABLE_NAME_SUFFIX = "_all";

    /**
     * clickhouse 存储引擎
     */
    public static final String CLICK_HOUSE_ENGINE = "MergeTree";

    /**
     * 读写clickhouse每页大小（最大插入100w个字段）
     */
    public static final Integer CLICK_HOUSE_PAGE_SIZE = 1000000;
}
