package com.ikas.ai.framework.enums;

/**
 * @Description: 节点类型
 * @Author: qi.yilai
 * @Date: 2022/8/10 16:55
 * @Version: 1.0.0
 **/
public enum NodeType {

    READ_DATA("read_data", "静态数据输入"),

    VARIABLE_SET("variable_set", "变量设定"),

    DATA_PARTITION("data_partition", "数据分割"),

    FITTING_OF_POLYNOMIAL("fitting_of_polynomial", "多项式拟合"),

    PREDICTOR_AND_SCORER("predictor_and_scorer", "回归预测"),

    PARAM_WARN("param_warn", "参数预警"),

    WARN_VERIFY("warn_verify", "预警验证"),


    NULL_HANDLE("null_handle", "空值处理"),

    MODEL_IMPORT("model_input", "模型导入"),

    MODEL_STORE("model_store", "模型存储"),

    NOISE_DATA_PROCESS("noise_data_process", "噪音数据处理"),

    CORRELATION_COEFFICIENT_FEATURE_EXTRACTION("correlation_coefficient_feature_extraction", "相关系数特征筛选"),

    CLASSIFICATION_FORECAST("classification_forecast", "分类预测"),

    TIME_RESAMPLE("time_resample", "时间重采样"),

    DATA_FILTER("data_filter", "数据过滤/行过滤"),

    STAMP_TO_DATETIME("stamp_to_datetime", "时间戳 (int64) 转日期时间类型组件"),

    STR_TO_DATETIME("str_to_datetime", "字符串类型转日期时间类型"),

    TABLE_PIVOT("table_pivot", "表格透视"),

    DATA_CONCAT("data_concat", "数据拼接"),

    DATA_MERGE("data_merge", "数据合并"),

    CORRELATION_COEFFICIENT_APPLY("correlation_coefficient_apply", "相关系数过滤应用组件"),

    KAFKA_INPUT("kafka_input", "kafka输入"),

    KAFKA_OUTPUT("kafka_out", "kafka输出"),

    PYTHON_EXTENSION_PROGRAM("python_extension_program", "python扩展编程"),

    SQL_PROGRAM("sql_program", "sql编程"),

    DORIS_OUTPUT("doris_out", "doris输出"),

    DORIS_INPUT("doris_input", "doris输入"),

    GROUP_COLLECT("group_collect", "分组汇总"),

    PCA("pca", "pca主成分分析"),

    PCA_APPLY("pca_apply", "主成分分析应用"),

    PLS("pls", "偏最小二乘回归"),

    ANOVA("anova", "方差分析"),

    HOTELLING_T2("hotelling_t2", "Hotelling T^2检验"),

    SYNC_INPUT("sync_input", "同步输入"),

    SYNC_OUTPUT("sync_out", "同步输出"),

    MATH_STATISTICS("math_statistics", "数学统计"),

    FORMULA_CALCULATE("formula_calculate", "公式计算"),

    PREDICT("predict", "条件判断"),

    AND_COMPOSITION_PREDICT("and_composition_predict", "AND组合判断"),

    OR_COMPOSITION_PREDICT("or_composition_predict", "OR组合判断"),

    COMPOSITION_PREDICT("composition_predict", "组合判断"),

    EXPERT_CONCLUSION("expert_conclusion", "专家结论"),

    SUB_FLOW("sub_flow", "子流程"),

    SUB_FLOW_INPUT("sub_flow_input", "子流程输入"),

    SUB_FLOW_OUTPUT("sub_flow_output", "子流程输出"),

    VERTICA_MERGE("vertical_merge","数据追加"),

    DISTRIBUTED_SPARK_SQL("distributed_spark_sql","sql编辑窗口"),

    DATA_TYPE_CONVERT("data_type_convert", "数据类型转换"),

    DISTRIBUTE_PMML("distribute_pmml", "分布式模型转pmml"),

    DISTRIBUTE_LOAD_PMML("distribute_load_pmml", "分布式加载pmml模型"),

    CHI_SQUARED_TEST("chi_square_test","卡方检验"),

    MULTI_CLASSIFIER_EVALUATOR("multi_class_evaluation","多分类评估器"),

    BINARY_CLASSIFIER_EVALUATOR("binary_classifier_evaluator","二分类评估器"),

    REGRESSION_EVALUATION("regression_evaluation","回归评估器"),

    KMEANS("kmeans","kmeans聚类"),

    CLUSTER_EVALUATION("cluster_evaluation","聚类评估器"),

    HORIZONTAL_MERGE("horizontal_merge", "数据连接"),

    LOGISTIC_REGRESSION_BINARY_CLASSIFICATION("logistic_regression_binary_classification","逻辑回归二分类"),

    LOGISTIC_REGRESSION_MULTICLASS_CLASSIFICATION("logistic_regression_multiclass_classification","逻辑回归多分类"),

    NAIVE_BAYES_BINARY_CLASSIFICATION("naive_bayes_binary_classification","朴素贝叶斯二分类"),

    NAIVE_BAYES_MULTICLASS_CLASSIFICATION("naive_bayes_multiclass_classification","朴素贝叶斯多分类"),

    XGBOOST_REGRESSION("xgboost_regression","xgboost回归"),

    XGBOOST_BINARY_CLASSIFICATION("xgboost_binary_classification","xgboost二分类"),

    XGBOOST_MULTICLASS_CLASSIFICATION("xgboost_multiclass_classification","xgboost多分类"),

    CATBOOST_REGRESSION("catboost_regression","catboost回归"),

    CATBOOST_BINARY_CLASSIFICATION("catboost_binary_classification","catboost二分类"),

    CATBOOST_MULTICLASS_CLASSIFICATION("catboost_multiclass_classification","catboost多分类"),

    MLP_REGRESSION("mlp_regression","mlp回归"),

    MLP_BINARY_CLASSIFICATION("mlp_binary_classification","mlp二分类"),

    MLP_MULTICLASS_CLASSIFICATION("mlp_multiclass_classification","mlp多分类"),

    KNN_BINARY_CLASSIFICATION("knn_binary_classification","knn二分类"),

    KNN_MULTICLASS_CLASSIFICATION("knn_multiclass_classification","knn多分类"),

    LIGHTGBM_REGRESSION("lightgbm_regression","lightgbm回归"),

    LIGHTGBM_BINARY_CLASSIFICATION("lightgbm_binary_classification","lightgbm二分类"),

    LIGHTGBM_MULTICLASS_CLASSIFICATION("lightgbm_multiclass_classification","lightgbm多分类"),

    SVM_BINARY_CLASSIFICATION("svm_binary_classification","svm二分类"),

    SVM_MULTICLASS_CLASSIFICATION("svm_multiclass_classification","svm多分类"),

    LSTM_REGRESSION("lstm_regression","LSTM回归"),

    LSTM_BINARY_CLASSIFICATION("lstm_binary_classification","LSTM二分类"),

    LSTM_MULTICLASS_CLASSIFICATION("lstm_multiclass_classification","LSTM多分类"),

    LSTM_TIME_SERIES("lstm_time_series","LSTM时序"),

    LINEAR_REGRESSION("linear_regression", "线性回归"),

    RANDOM_FOREST_REGRESSION("random_forest_regression", "随机森林回归"),

    RANDOM_FOREST_BINARY_CLASSIFICATION("random_forest_binary_classification", "随机森林二分类"),

    RANDOM_FOREST_MULTICLASS_CLASSIFICATION("random_forest_multiclass_classification", "随机森林多分类"),

    DECISION_TREE_REGRESSION("decision_tree_regression", "决策树回归"),

    DECISION_TREE_BINARY_CLASSIFICATION("decision_tree_binary_classification", "决策树二分类"),

    DECISION_TREE_MULTICLASS_CLASSIFICATION("decision_tree_multiclass_classification", "决策树多分类"),

    ISOLATION_FOREST("isolation_forest","独立森林"),

    T_TEST("t_test","T校验"),

    KS_TEST("ks_test","KS校验"),

    DATA_SOURCE_INPUT("data_source_input", "数据库输入"),

    DATA_SOURCE_OUTPUT("data_source_output", "数据库输出"),

    DATA_VIEW_INPUT("data_view_input", "动态数据输入"),

    STATE_MATRIX("state_matrix", "状态矩阵"),

    VBM_PREDICT("vbm_predict", "vbm预测"),

    VBM_WARNING("vbm_warning", "vbm告警"),

    DEFINITE_INTEGRAL("definite_integral", "定积分"),

    FORMULA_CALCULATE_MULTI("formula_calculate_multi", "多行公式计算"),

    FLOW_PARAM("flow_param", "流程参数"),

    DEAD_POINT_WARNING_ZHJP("dead_point_warning_zhjp", "死点预警"),

    RESIDUAL_ALERT_ZHJP("residual_alert_zhjp", "残差预警"),

    STEP_ALERT_ZHJP("step_alert_zhjp", "阶跃预警"),

    LONG_PERIOD_WARNING_ZHJP("long_period_warning_zhjp", "长周期预警"),

    ACTUAL_VALUE_ALERT("actual_value_alert", "实际值预警"),

    MULTIPLE_SELECTION_WARNING("multiple_selection_warning", "多参数预警"),

    SLIDING_WINDOW("sliding_window", "滑动窗口"),

    HOTSPOT_ZHJP("hotspot_zhjp", "热点"),

    COLDSPOT_ZHJP("coldspot_zhjp", "冷点"),

    TIMER("timer", "计时器"),

    DATA_CLEANING_ZHJP("data_cleaning_zhjp", "数据清洗"),

    COLUMN_SELECT("column_select", "列选择"),

    STABLE_CONDITION_RECOGNITION_AND_SAMPLE_SLICING("stable_condition_recognition_and_sample_slicing", "稳定工况识别和样本切片"),

    COLUMN_RENAME("column_rename","列重命名"),

    COMPOSITION_ALERT("composition_alert","单参数预警"),

    TIME_SERIES_DATA_SOURCE_OUT("time_series_data_source_out", "时序数据源输出"),

    DATA_ROUTE("data_route", "数据路由"),

    STABLE_CONDITION_IDENTIFICATION("stable_condition_identification", "稳定工况识别"),

    MISSING_VALUE_HANDLER("missing_value_handler", "缺失值处理"),

    ACTUAL_VALUE_ALERT_ZHJP("actual_value_alert_zhjp", "实际值预警(智慧监盘)"),

    VBM_PREDICTION_ZHJP("VBM_prediction_zhjp", "vbm预测(智慧监盘)"),

    VOLATILITY_ALERT("volatility_alert", "抖动预警(智慧监盘)"),

    DATA_SORT("data_sort", "数据排序"),

    METE_DATA_INPUT("mete_data_input", "测点数据输入"),

    FAULT_DIAGNOSIS_ZHJP("fault_diagnosis_zhjp", "故障诊断"),

    STATUS_CHANGE_RECOGNIZE("status_change_recognize", "状态变更识别"),

    FOR_CYCLE_START("for_cycle_start", "计数循环开始"),

    FOR_CYCLE_END("for_cycle_end", "计数循环结束"),

    FOR_CYCLE("for_cycle", "计数循环"),

    WHILE_CYCLE_START("while_cycle_start", "条件循环开始"),

    WHILE_CYCLE_END("while_cycle_end", "条件循环结束"),

    WHILE_CYCLE("while_cycle", "条件循环"),

    GROUP_CYCLE("group_cycle", "分组循环"),

    GROUP_CYCLE_START("group_cycle_start", "分组循环开始"),

    GROUP_CYCLE_END("group_cycle_end", "分组循环结束"),

    PARTITION_CYCLE_START("partition_cycle_start", "分块循环开始"),

    PARTITION_CYCLE_END("partition_cycle_end", "分块循环结束"),

    PARTITION_CYCLE("partition_cycle", "分块循环"),
    ;

    private String code;

    private String nodeName;

    NodeType(String code, String nodeName) {
        this.code = code;
        this.nodeName = nodeName;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public static NodeType of(String nodeTypeCode) {
        for (NodeType nodeType : NodeType.values()) {
            if (nodeType.getCode() == nodeTypeCode || nodeType.getCode().equals(nodeTypeCode)) {
                return nodeType;
            }
        }
        return null;
    }

}
