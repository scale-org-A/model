package com.ikas.ai.server.module.flow.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONValidator;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalNotification;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.common.feign.RemoteResourceClient;
import com.ikas.ai.common.model.BinaryTuple;
import com.ikas.ai.common.model.dto.DbQueryDataDTO;
import com.ikas.ai.common.utils.Base64Util;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.RSAUtils;
import com.ikas.ai.enums.DataTypeEnum;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.framework.model.HttpInvokeResult;
import com.ikas.ai.server.common.column.ColumnType;
import com.ikas.ai.server.common.column.ColumnTypeUtil;
import com.ikas.ai.server.module.flow.dto.*;
import com.ikas.ai.server.module.flow.http.ValidExpressionForPredictInvoker;
import com.ikas.ai.server.module.flow.http.ValidExpressionInvoker;
import com.ikas.ai.server.module.flow.model.ModelProcParams;
import com.ikas.ai.server.module.model.http.RegexMatchInvoker;
import com.ikas.ai.server.module.model.http.WildcardMatchInvoker;
import com.ikas.ai.utils.CharacterReplaceUtils;
import com.taosdata.jdbc.TSDBDriver;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.http.HttpStatus;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.AlterConsumerGroupOffsetsOptions;
import org.apache.kafka.clients.admin.AlterConsumerGroupOffsetsResult;
import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.common.TopicPartition;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.catalyst.parser.ParserInterface;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.Base64Utils;

import javax.annotation.Resource;
import java.sql.*;
import java.text.ParseException;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Description: 节点配置功能服务类
 * @Author: qi.yilai
 * @Date: 2022/11/3 11:31
 * @Version: 1.0.0
 **/
@Service
@Slf4j
public class NodeConfigFunctionService implements InitializingBean {

    private static final String KAFKA_SERIALIZER = "org.apache.kafka.common.serialization.StringDeserializer";
    private static final String EARLIEST = "earliest";
    private static final String LATEST = "latest";
    private static final String TIMESTAMP_OFFSET_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final String DORIS_CLASS_NAME = "com.mysql.cj.jdbc.Driver";
    private static final String DORIS_SQL_STATEMENT_FIRST = "%s LIMIT 1";
    private static final String DORIS_URL = "jdbc:mysql://%s:%d/%s?rewriteBatchedStatements=true";

    /**
     * tdEngine
     */
    private static final String SHOW_SUPER_TABLES_SQL = "SHOW STABLES";
    private static final String SHOW_CREATE_STABLE_TAGS_SQL = "SHOW TABLE TAGS FROM %s.%s";
    private static final String DESC_SUPER_TABLE_SQL = "DESC %s.%s";
    private static final String SHOW_TAG_VALUE_SQL = "SELECT table_name, tag_value FROM information_schema.ins_tags WHERE db_name = ? AND stable_name = ? AND tag_name = ?";
    private static final String TD_URL_PATTERN = "(jdbc:TAOS-RS://)(?:[^,]+?,)*([^,/]+?)([/?].*)";

    /**
     * 验证 ``或者 ` `
     */
    private static final Pattern EXPRESSION_PATTERN = Pattern.compile(".*`\\s*`.*");

    @Value("${rsa.private.key}")
    private String privateKey;
    @Value(value = "${flow.algorithm.node.remoteHost}")
    private String remoteHost;

    @Autowired
    private ModelProcParamsService modelProcParamsService;
    @Resource
    private RemoteResourceClient remoteResourceClient;
    private SparkSession spark;
    private ParserInterface parser;

    @Value("${flow.algorithm.node.remoteHost}")
    private String sparkUrl;
    public static final Integer DATA_VIEW_TOTAL = 10000;

    private Map<String, String> aliasMap = Maps.newHashMap();

    @Override
    public void afterPropertiesSet() throws Exception {
        // 初始化别名
        Stream.iterate(1, t -> t + 1).limit(100).forEach(t -> {
            aliasMap.put("df" + t, "d" + t);
        });

        // 创建SparkSession
        spark = SparkSession.builder()
                .appName("SparkIntegration")
                .master("local")
                .getOrCreate();
        parser = spark.sessionState().sqlParser();
    }

    private LoadingCache<String, KafkaConsumer<String, String>> loadingCache = CacheBuilder.newBuilder()
            .maximumSize(1024)
            .expireAfterWrite(3, TimeUnit.HOURS)
            .expireAfterAccess(3, TimeUnit.HOURS)
            .removalListener((RemovalNotification<String, KafkaConsumer<String, String>> t) -> {
                try {
                    KafkaConsumer kafkaConsumer = t.getValue();
                    kafkaConsumer.unsubscribe();
                    kafkaConsumer.close();
                    log.info("KafkaConsumer[{}] removed", t.getKey());
                } catch (Exception e) {
                    log.error("remove error", e);
                }
            }).build(new CacheLoader<String, KafkaConsumer<String, String>>() {
                @Override
                public KafkaConsumer<String, String> load(String key) {
                    return createConsumer(key);
                }
            });

    /**
     * 连接kafka
     *
     * @param kafkaCfgDTO
     * @return
     */
    public boolean connectKafka(KafkaCfgDTO kafkaCfgDTO) {
        try {
            String keyConsumer = JSON.toJSONString(kafkaCfgDTO);
            KafkaConsumer kafkaConsumer = loadingCache.get(keyConsumer);
            if (Objects.isNull(kafkaConsumer)) {
                return false;
            }
        } catch (Exception exception) {
            log.error("连接kafka失败", exception);
            return false;
        }
        return true;
    }

    /**
     * 读取kafka一行数据
     *
     * @param kafkaCfgDTO
     * @return
     */
    public KafkaTemplateDataDTO peekDataFromKafka(KafkaCfgDTO kafkaCfgDTO) {
        KafkaConsumer<String, String> kafkaConsumer;
        try {
            kafkaConsumer = loadingCache.get(cacheKey(kafkaCfgDTO));
        } catch (ExecutionException e) {
            log.error("连接kafka失败", e);
            throw new BusinessException("kafka连接失败");
        }
        synchronized (kafkaConsumer) {
            ConsumerRecords<String, String> records = pollData(kafkaConsumer, kafkaCfgDTO);

            if (records.isEmpty()) {
                int retryTimes = 0;
                while (retryTimes < 3 && records.isEmpty()) {
                    retryTimes++;
                    log.info("重试第{}次", retryTimes);
                    records = pollData(kafkaConsumer, kafkaCfgDTO);
                }
            }

            if (records.isEmpty()) {
                throw new BusinessException("成功连接kafka, 但无法获取指定topic数据(或者topic不存在数据)");
            }
            String target = null;
            for (ConsumerRecord<String, String> record : records) {
                String topic = record.topic();
                String data = record.value();

                if (topic.equals(kafkaCfgDTO.getKafkaTopic())) {
                    target = data;
                    break;
                }
            }
            if (StringUtils.isEmpty(target)) {
                throw new BusinessException("成功连接kafka, 但无法获取指定topic数据(或者topic不存在数据)");
            }
            JSONValidator validator = JSONValidator.from(target);
            if (!validator.validate()) {
                throw new BusinessException("读取的数据不是json格式数据");
            }

            KafkaTemplateDataDTO kafkaTemplateDataDTO = new KafkaTemplateDataDTO();
            kafkaTemplateDataDTO.setContent(target);
            kafkaTemplateDataDTO.setColumnTypes(ColumnTypeUtil.parseJSONString(target));
            kafkaConsumer.commitSync();
            return kafkaTemplateDataDTO;
        }
    }

    private String cacheKey(KafkaCfgDTO kafkaCfgDTO) {
        KafkaCfgDTO dto = new KafkaCfgDTO();
        dto.setKafkaHost(kafkaCfgDTO.getKafkaHost());
        dto.setKafkaGroup(kafkaCfgDTO.getKafkaGroup());
        dto.setReadType(kafkaCfgDTO.getReadType());
        dto.setKafkaConnectTimeout(kafkaCfgDTO.getKafkaConnectTimeout());
        return JSON.toJSONString(dto);
    }

    /**
     * 获取数据
     *
     * @param kafkaConsumer
     * @param kafkaCfgDTO
     * @return
     */
    private ConsumerRecords<String, String> pollData(KafkaConsumer<String, String> kafkaConsumer, KafkaCfgDTO kafkaCfgDTO) {
        if (kafkaCfgDTO.getReadType() == 1 || kafkaCfgDTO.getReadType() == 2) {
            kafkaConsumer.subscribe(Lists.newArrayList(kafkaCfgDTO.getKafkaTopic()));
            return kafkaConsumer.poll(Duration.ofMillis(kafkaCfgDTO.getKafkaConnectTimeout()));
        }

        int partionSize = kafkaConsumer.partitionsFor(kafkaCfgDTO.getKafkaTopic()).size();
        if (kafkaCfgDTO.getPartionNumber() < 0 || kafkaCfgDTO.getPartionNumber() >= partionSize) {
            throw new BusinessException(String.format("最大分区编号为: %d", partionSize - 1));
        }
        TopicPartition topicPartition = new TopicPartition(kafkaCfgDTO.getKafkaTopic(), kafkaCfgDTO.getPartionNumber());
        kafkaConsumer.assign(Lists.newArrayList(topicPartition));

        // 指定分区偏移
        if (kafkaCfgDTO.getReadType() == 3) {
            kafkaConsumer.seek(topicPartition, kafkaCfgDTO.getPartionOffset());
            submitOffset(kafkaCfgDTO);
            return kafkaConsumer.poll(Duration.ofMillis(kafkaCfgDTO.getKafkaConnectTimeout()));
        }
        // 指定时间分区
        if (kafkaCfgDTO.getReadType() == 4) {
            Map<TopicPartition, Long> timestampOffsetMap = Maps.newHashMap();
            try {
                long millseconds = DateUtils.parseDate(kafkaCfgDTO.getTimestampOffset(), TIMESTAMP_OFFSET_PATTERN).getTime();
                timestampOffsetMap.put(topicPartition, millseconds);
                Map<TopicPartition, OffsetAndTimestamp> offsetAndTimestampMap = kafkaConsumer.offsetsForTimes(timestampOffsetMap);
                OffsetAndTimestamp offsetAndTimestamp = offsetAndTimestampMap.get(topicPartition);
                if (Objects.isNull(offsetAndTimestamp)) {
                    throw new BusinessException(String.format("时间戳%s超过最大时间偏移", kafkaCfgDTO.getTimestampOffset()));
                }
                kafkaConsumer.seek(topicPartition, offsetAndTimestamp.offset());
                submitOffset(kafkaCfgDTO, offsetAndTimestamp.offset());
            } catch (ParseException exception) {
                throw new BusinessException(String.format("时间戳偏移量格式异常，格式必须为: %s", TIMESTAMP_OFFSET_PATTERN));
            }
            return kafkaConsumer.poll(Duration.ofMillis(kafkaCfgDTO.getKafkaConnectTimeout()));
        }
        throw new BusinessException("暂时只支持4种【开始读取位置】");
    }

    private KafkaConsumer<String, String> createConsumer(String key) {
        KafkaCfgDTO kafkaCfgDTO = JSONArray.parseObject(key, KafkaCfgDTO.class);
        Properties properties = new Properties();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaCfgDTO.getKafkaHost());
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, KAFKA_SERIALIZER);
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, KAFKA_SERIALIZER);
        properties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        properties.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 1);
        // 采用类似广播模式
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, kafkaCfgDTO.getKafkaGroup() + "_" + UUID.randomUUID());
        if (kafkaCfgDTO.getReadType() == 1) {
            properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, EARLIEST);
        } else if (kafkaCfgDTO.getReadType() == 2) {
            properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, LATEST);
        }

        properties.put(ConsumerConfig.REQUEST_TIMEOUT_MS_CONFIG, kafkaCfgDTO.getKafkaConnectTimeout());
        String generatedClientId = String.format("consumer-%s-%d", kafkaCfgDTO.getKafkaGroup(), 1);
        properties.put(ConsumerConfig.CLIENT_ID_CONFIG, generatedClientId);
        KafkaConsumer<String, String> kafkaConsumer = new KafkaConsumer<>(properties);
        kafkaConsumer.listTopics(Duration.ofMillis(kafkaCfgDTO.getKafkaConnectTimeout()));
        return kafkaConsumer;
    }

    /**
     * 提交偏移量
     *
     * @param kafkaCfgDTO
     */
    private void submitOffset(KafkaCfgDTO kafkaCfgDTO) {
        // 1. 配置 AdminClient
        Properties props = new Properties();
        props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaCfgDTO.getKafkaHost());

        try (AdminClient adminClient = AdminClient.create(props)) {
            // 2.初始化参数
            String groupId = kafkaCfgDTO.getKafkaGroup();
            TopicPartition partition = new TopicPartition(kafkaCfgDTO.getKafkaTopic(), kafkaCfgDTO.getPartionNumber());
            long targetOffset = kafkaCfgDTO.getPartionOffset();
            // 3. 创建偏移量修改请求
            Map<TopicPartition, OffsetAndMetadata> offsets = new HashMap<>();
            offsets.put(partition, new OffsetAndMetadata(targetOffset));
            AlterConsumerGroupOffsetsOptions options = new AlterConsumerGroupOffsetsOptions();
            // 4. 执行偏移量修改
            AlterConsumerGroupOffsetsResult result = adminClient.alterConsumerGroupOffsets(groupId, offsets, options);
            // 5. 验证结果（阻塞等待操作完成）
            result.all().get();
            log.info("kafka修改偏移量成功");
        } catch (ExecutionException | InterruptedException e) {
            throw new BusinessException("kafka修改偏移量失败");
        }
    }

    /**
     * 提交偏移量（时间偏移量使用）
     *
     * @param kafkaCfgDTO
     */
    private void submitOffset(KafkaCfgDTO kafkaCfgDTO, long offset) {
        // 1. 配置 AdminClient
        Properties props = new Properties();
        props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaCfgDTO.getKafkaHost());

        try (AdminClient adminClient = AdminClient.create(props)) {
            // 2.初始化参数
            String groupId = kafkaCfgDTO.getKafkaGroup();
            TopicPartition partition = new TopicPartition(kafkaCfgDTO.getKafkaTopic(), kafkaCfgDTO.getPartionNumber());
            // 3. 创建偏移量修改请求
            Map<TopicPartition, OffsetAndMetadata> offsets = new HashMap<>();
            offsets.put(partition, new OffsetAndMetadata(offset));
            AlterConsumerGroupOffsetsOptions options = new AlterConsumerGroupOffsetsOptions();
            // 4. 执行偏移量修改
            AlterConsumerGroupOffsetsResult result = adminClient.alterConsumerGroupOffsets(groupId, offsets, options);
            // 5. 验证结果（阻塞等待操作完成）
            result.all().get();
            log.info("kafka修改偏移量成功");
        } catch (ExecutionException | InterruptedException e) {
            throw new BusinessException("kafka修改偏移量失败");
        }
    }

    /**
     * 获取doris 数据
     *
     * @param dorisCfgDTO
     * @return
     */
    public DorisTemplateDataDTO peekDataFromDoris(DorisCfgDTO dorisCfgDTO) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            Class.forName(DORIS_CLASS_NAME);
            String dorisUrl = String.format(DORIS_URL, dorisCfgDTO.getDorisIp(), dorisCfgDTO.getQueryPort(), dorisCfgDTO.getDatabaseName());
            connection = DriverManager.getConnection(dorisUrl, dorisCfgDTO.getUserName(), dorisCfgDTO.getPassword());
            String sql = replaceContent(dorisCfgDTO.getSqlStatement(), dorisCfgDTO.getModelProcDefId());

            // 替换上次运行的运行时流程参数
            if (!CollectionUtil.isEmpty(dorisCfgDTO.getRuntimeFlowParam())) {
                sql = CharacterReplaceUtils.resolvePlaceholders(sql, dorisCfgDTO.getRuntimeFlowParam());
            }

            if (!sql.contains("limit") && !sql.contains("LIMIT")) {
                sql = String.format(DORIS_SQL_STATEMENT_FIRST, CharacterReplaceUtils.replaceCompareCharacter(sql));
            } else {
                sql = CharacterReplaceUtils.replaceCompareCharacter(sql);
            }
            preparedStatement = connection.prepareStatement(sql);

            resultSet = preparedStatement.executeQuery();

            ResultSetMetaData resultMetaData = resultSet.getMetaData();
            int columnCount = resultSet.getMetaData().getColumnCount();

            JSONObject jsonObject = new JSONObject();
            if (!resultSet.next()) {
                throw new BusinessException("当前doris查询条件无法获取数据");
            }

            List<ColumnType> columnTypes = Lists.newArrayList();

            for (int i = 1; i <= columnCount; i++) {
                jsonObject.put(resultMetaData.getColumnName(i), resultSet.getObject(i));

                ColumnType columnType = new ColumnType();
                columnType.setColumnName(resultMetaData.getColumnName(i));
                DataTypeEnum dataTypeEnum = convertFromDorisType(resultMetaData.getColumnTypeName(i));
                columnType.setType(dataTypeEnum.getCode());
                columnTypes.add(columnType);
            }

            DorisTemplateDataDTO dorisTemplateDataDTO = new DorisTemplateDataDTO();
            dorisTemplateDataDTO.setContent(jsonObject.toJSONString());
            dorisTemplateDataDTO.setColumnTypes(columnTypes);

            return dorisTemplateDataDTO;

        } catch (Exception e) {
            log.error("创建Doris链接失败", e);
            throw new BusinessException("连接或读取Doris数据失败: Doris log=" + e.getMessage());
        } finally {
            try {
                if (Objects.nonNull(resultSet)) {
                    resultSet.close();
                }
                if (Objects.nonNull(preparedStatement)) {
                    preparedStatement.close();
                }
                if (Objects.nonNull(connection)) {
                    connection.close();
                }
            } catch (Exception exception) {
                log.error("关闭资源失败", exception);
            }
        }
    }

    /**
     * 使用SPEL替换流程参数
     *
     * @param original
     * @param modelProcDefId
     * @return
     */
    private String replaceContent(String original, Long modelProcDefId) {
        List<ModelProcParams> params = modelProcParamsService.getProcDefParams(modelProcDefId);
        Map<String, Object> variablesMap = params.stream().collect(Collectors.toMap(ModelProcParams::getColumn, ModelProcParams::getValue));
        return CharacterReplaceUtils.resolvePlaceholders(original, variablesMap);
    }

    private DataTypeEnum convertFromDorisType(String sourceType) {
        if (sourceType.equals("TINYINT") || sourceType.equals("SMALLINT") || sourceType.equals("INT")) {
            return DataTypeEnum.INT;
        } else if (sourceType.equals("BIGINT") || sourceType.equals("LARGEINT")) {
            return DataTypeEnum.BIGINT;
        } else if (sourceType.equals("FLOAT")) {
            return DataTypeEnum.FLOAT;
        } else if (sourceType.equals("DOUBLE") || sourceType.equals("DECIMAL")) {
            return DataTypeEnum.DOUBLE;
        } else if (sourceType.equals("DATE")) {
            return DataTypeEnum.DATE;
        } else if (sourceType.equals("DATETIME")) {
            return DataTypeEnum.TIMESTAMP;
        } else if (sourceType.equals("CHAR") || sourceType.equals("VARCHAR") || sourceType.equals("STRING")) {
            return DataTypeEnum.STRING;
        }
        return DataTypeEnum.STRING;
    }

    /**
     * 匹配通配符
     *
     * @param columns
     * @param expression
     * @param caseSensitive
     * @return
     */
    public VariableSetRespDTO testWildCard(List<String> columns, String expression, boolean caseSensitive) {
        JSONObject jsonObject = testWildcardWithPython(columns, Base64Util.decodeString(expression), caseSensitive);
        JSONArray matchedList = jsonObject.getJSONArray("matched_list");
        JSONArray unmatchedList = jsonObject.getJSONArray("unmatched_list");
        return VariableSetRespDTO.builder().matcthColumns(JSONArray.parseArray(matchedList.toJSONString(), String.class)).notMatchColumns(JSONArray.parseArray(unmatchedList.toJSONString(), String.class)).build();
    }

    /**
     * 匹配正则表达式
     *
     * @param columns
     * @param expression
     * @param caseSensitive
     * @return
     */
    public VariableSetRespDTO testRegex(List<String> columns, String expression, boolean caseSensitive) {
        JSONObject jsonObject = testRegexWithPython(columns, Base64Util.decodeString(expression), caseSensitive);
        JSONArray matchedList = jsonObject.getJSONArray("matched_list");
        JSONArray unmatchedList = jsonObject.getJSONArray("unmatched_list");
        return VariableSetRespDTO.builder().matcthColumns(JSONArray.parseArray(matchedList.toJSONString(), String.class)).notMatchColumns(JSONArray.parseArray(unmatchedList.toJSONString(), String.class)).build();
    }

    public JSONObject testRegexWithPython(List<String> columns, String expression, boolean caseSensitive) {
        RegexMatchInvoker regexMatchInvoker = new RegexMatchInvoker(remoteHost);
        HttpInvokeResult<JSONObject> httpInvokeResult = regexMatchInvoker.invoke(columns, expression, caseSensitive);
        if (httpInvokeResult.getCode() == org.apache.http.HttpStatus.SC_OK) {
            return httpInvokeResult.getData();
        }
        return null;
    }

    public JSONObject testWildcardWithPython(List<String> columns, String expression, boolean caseSensitive) {
        WildcardMatchInvoker wildcardMatchInvoker = new WildcardMatchInvoker(remoteHost);
        HttpInvokeResult<JSONObject> httpInvokeResult = wildcardMatchInvoker.invoke(columns, expression, caseSensitive);
        if (httpInvokeResult.getCode() == org.apache.http.HttpStatus.SC_OK) {
            return httpInvokeResult.getData();
        }
        return null;
    }


    /**
     * 多输入横向合并，将json表示的图形关系转换成 sparksql
     * 结构如下：
     * {
     * "tables": [
     * "df1": ["column1", "column2", ... "columnn"],
     * "df2": ["column1", "column2", ... "columnn"],
     * "df2": ["column1", "column2", ... "columnn"]
     * ]
     * "lines": [
     * {
     * "leftTable":"df1",
     * "rightTable": "df2",
     * "relation": {
     * "link": "INNER JOIN",
     * "metaData": [
     * {
     * "leftTableColumn": "columnA",
     * "rightTableColumn": "columnB"
     * },
     * {
     * "leftTableColumn": "columnC",
     * "rightTableColumn": "columnD"
     * }
     * ]
     * }
     * },
     * {
     * "leftTable":"df2",
     * "rightTable": "df3",
     * "relation": {
     * "link": "LEFT OUTER JOIN",
     * "metaData": [
     * {
     * "leftTableColumn": "columnC",
     * "rightTableColumn": "columnE"
     * }
     * ]
     * }
     * }
     * ]
     * }
     *
     * @param root
     * @return
     */
    public String translate(JSONObject root) {
        JSONArray jsonArray = root.getJSONArray("lines");
        List<String> tables = Lists.newArrayList();
        List<TableLinkDTO> linkDTOList = Lists.newArrayList();

        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject jsonObject = (JSONObject) jsonArray.get(i);
            String leftTableName = jsonObject.getString("leftTable");
            String rightTableName = jsonObject.getString("rightTable");
            if (!tables.contains(leftTableName)) {
                tables.add(leftTableName);
            }
            if (!tables.contains(rightTableName)) {
                tables.add(rightTableName);
            }

            JSONObject relation = jsonObject.getJSONObject("relation");

            String link = relation.getString("link");
            JSONArray metaDatas = relation.getJSONArray("metaData");
            List<BinaryTuple<String, String>> joinColumns = Lists.newArrayList();

            for (int j = 0; j < metaDatas.size(); j++) {
                JSONObject metaData = (JSONObject) metaDatas.get(j);
                String leftTableColumn = metaData.getString("leftTableColumn");
                String rightTableColumn = metaData.getString("rightTableColumn");
                joinColumns.add(BinaryTuple.of(leftTableColumn, rightTableColumn));
            }
            TableLinkDTO tableLinkDTO = TableLinkDTO.builder().link(link).leftTable(leftTableName).rightTable(rightTableName).metaData(joinColumns).build();
            linkDTOList.add(tableLinkDTO);
        }
        return createSparkSql(tables, linkDTOList);
    }

    /**
     * 构建spark sql语句
     * <p>
     * eg :
     * <p>
     * SELECT d1.*, d2.*, d3.* FROM
     * df1 d1 INNER JOIN df2 d2 ON d1.colmunA = d2.columnB
     * LEFT OUTER JOIN df3 d3 ON d3.columnC = d2.columnD
     *
     * @param tables
     * @param linkDTOList
     * @return
     */
    private String createSparkSql(List<String> tables, List<TableLinkDTO> linkDTOList) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("SELECT ");
        String selectColumn = tables.stream().map(t -> aliasMap.get(t) + ".*").collect(Collectors.joining(", "));
        stringBuffer.append(selectColumn);
        stringBuffer.append(" FROM ");
        for (int i = 0; i < linkDTOList.size(); i++) {
            TableLinkDTO dto = linkDTOList.get(i);
            if (i == 0) {
                stringBuffer.append(dto.getLeftTable() + " " + aliasMap.get(dto.getLeftTable()) + " ");
            }
            stringBuffer.append(dto.getLink() + " " + dto.getRightTable() + " " + aliasMap.get(dto.getRightTable()) + " ");
            List<String> joinColumns = Lists.newArrayList();
            for (BinaryTuple<String, String> tuple : dto.getMetaData()) {
                joinColumns.add(aliasMap.get(dto.getLeftTable()) + ".`" + tuple.getData1() + "` = " + aliasMap.get(dto.getRightTable()) + ".`" + tuple.getData2() + "` ");
            }
            stringBuffer.append("ON " + String.join(" AND ", joinColumns));
        }
        return stringBuffer.toString();
    }

    public BinaryTuple<Boolean, String> validSparkExpression(String expression) {
        try {
            // 验证表达式
            // String expression = "(sin(col1) + col2) / k + col3 + substr(col4, 4, 100) + (colun1 % 5)/0";
            String originalExpression = Base64Util.decodeString(expression);
            if (EXPRESSION_PATTERN.matcher(originalExpression).matches()) {
                return BinaryTuple.of(false, "变量之间必须逗号分隔");
            }
            originalExpression = originalExpression.replaceAll("`.+?`", "`var`");
            if (originalExpression.contains("（") || originalExpression.contains("）")) {
                return BinaryTuple.of(false, "表达式（非变量）不支持中文括号");
            }
            if (originalExpression.contains("，")) {
                return BinaryTuple.of(false, "表达式（非变量）不支持中文逗号");
            }
            parser.parseExpression(originalExpression);
            return BinaryTuple.of(true, null);
        } catch (Exception e) {
            return BinaryTuple.of(false, "表达式语法错误");
        }
    }

    public List<JSONObject> mockCalculate(List<String> expressions) {
        ValidExpressionInvoker validExpressionInvoker = new ValidExpressionInvoker(sparkUrl);
        HttpInvokeResult<List<JSONObject>> result = validExpressionInvoker.invoke(expressions);
        if (result.getCode() == HttpStatus.SC_OK) {
            return result.getData();
        }
        return new ArrayList<>();
    }

    public List<JSONObject> mockCalculateForPredict(List<String> expressions) {
        ValidExpressionForPredictInvoker validExpressionForPredictInvoker = new ValidExpressionForPredictInvoker(sparkUrl);
        HttpInvokeResult<List<JSONObject>> result = validExpressionForPredictInvoker.invoke(expressions);
        if (result.getCode() == HttpStatus.SC_OK) {
            return result.getData();
        }
        return new ArrayList<>();
    }

    public void replaceExpression(ExpressionsDTO expressionsDTO) {
        List<String> list = expressionsDTO.getExpressions().stream().map(expression -> {
            String originalExpression = new String(Base64Utils.decodeFromString(expression));
            expression = replaceContent(originalExpression, expressionsDTO.getModelProcDefId());
            // 替换上次运行的运行时流程参数
            if (!CollectionUtil.isEmpty(expressionsDTO.getRuntimeFlowParam())) {
                expression = CharacterReplaceUtils.resolvePlaceholders(expression, expressionsDTO.getRuntimeFlowParam());
            }
            return Base64Utils.encodeToString(expression.getBytes());
        }).collect(Collectors.toList());
        expressionsDTO.setExpressions(list);
    }

    public void replaceExpression(ExpressionDTO expressionDTO) {
        String originalExpression = new String(Base64Utils.decodeFromString(expressionDTO.getExpression()));
        String expression = replaceContent(originalExpression, expressionDTO.getModelProcDefId());
        // 替换上次运行的运行时流程参数
        if (!CollectionUtil.isEmpty(expressionDTO.getRuntimeFlowParam())) {
            expression = CharacterReplaceUtils.resolvePlaceholders(expression, expressionDTO.getRuntimeFlowParam());
        }
        expressionDTO.setExpression(Base64Utils.encodeToString(expression.getBytes()));
    }

    /**
     * 测试数据源
     *
     * @param dataSourceQueryDataDTO
     * @return
     */
    public JSONObject testDataSource(DataSourceQueryDataDTO dataSourceQueryDataDTO) {
        dataSourceQueryDataDTO.setSqlQuery(Base64Util.decodeString(dataSourceQueryDataDTO.getSqlQuery()));
        // 替换全局流程参数
        String sql = replaceContent(dataSourceQueryDataDTO.getSqlQuery(), dataSourceQueryDataDTO.getModelProcDefId());
        // 替换上次运行的运行时流程参数
        if (!CollectionUtil.isEmpty(dataSourceQueryDataDTO.getRuntimeFlowParam())) {
            sql = CharacterReplaceUtils.resolvePlaceholders(sql, dataSourceQueryDataDTO.getRuntimeFlowParam());
        }
        DbQueryDataDTO dbQueryDataDTO = new DbQueryDataDTO();
        String regex = "(?i)(?<!\\w)limit\\s+(\\d+)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(sql);
        if (matcher.find()) {
            dbQueryDataDTO.setDataTotal(Integer.parseInt(matcher.group(1)));
        } else {
            dbQueryDataDTO.setDataTotal(DATA_VIEW_TOTAL);
        }
        dbQueryDataDTO.setSqlQuery(sql);
        dbQueryDataDTO.setPageSize(dataSourceQueryDataDTO.getPageSize());
        dbQueryDataDTO.setPage(dataSourceQueryDataDTO.getPage());

        JSONObject jsonObject = remoteResourceClient.queryData(dataSourceQueryDataDTO.getSourceId(), dbQueryDataDTO);
        if (jsonObject.getInteger("code") != HttpStatus.SC_OK) {
            throw new BusinessException("获取数据异常：" + jsonObject.getString("msg"));
        } else {
            return jsonObject.getJSONObject("data");
        }
    }

    private boolean hasLimitAtEnd(String sql) {
        sql = sql.trim();
        String lowerCaseSql = sql.toLowerCase();
        // 正则表达式用于匹配以 "limit" 开头，后面跟数字或数字逗号组合的情况
        String pattern = "limit\\s+\\d+(,\\s*\\d+)?$";
        return Pattern.compile(pattern).matcher(lowerCaseSql).find();
    }

    /**
     * 获取TDEngine连接
     *
     * @param dataSourceConfig
     * @return
     */
    private Connection getTDEngineConnection(JSONObject dataSourceConfig) {
        String jdbcUrl = dataSourceConfig.getString("url");
        String userName = dataSourceConfig.getString("user");
        String password = dataSourceConfig.getString("password");
        String decode = RSAUtils.decode(password, privateKey);
        if (!StringUtils.isEmpty(decode)) {
            password = decode;
        }
        Properties connProps = new Properties();
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_CHARSET, "UTF-8");
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_LOCALE, "en_US.UTF-8");
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_TIME_ZONE, "UTC-8");
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_PASSWORD, password);
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_USER, userName);
        Connection connection = null;
        try {
            String newUrl = jdbcUrl.replaceAll(TD_URL_PATTERN, "$1$2$3");
            connection = DriverManager.getConnection(newUrl, connProps);
        } catch (SQLException e) {
            log.error("无法连接TDEngine, 请检查配置参数", e);
            throw new BusinessException("无法连接TDEngine, 请检查配置参数");
        }
        if (Objects.isNull(connection)) {
            throw new BusinessException("无法连接TDEngine, 请检查配置参数");
        }
        return connection;
    }

    /**
     * 获取TDengine超级表列表
     *
     * @param dataSourceConfig
     * @return
     */
    public List<String> getTdEngineSuperTableNames(JSONObject dataSourceConfig) {
        Connection connection = getTDEngineConnection(dataSourceConfig);
        List<String> sTableNames = Lists.newArrayList();
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(SHOW_SUPER_TABLES_SQL);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                sTableNames.add(resultSet.getString("stable_name"));
            }
        } catch (SQLException e) {
            log.error("查询超级表列表异常", e);
            throw new BusinessException("查询超级表列表异常");
        }
        return sTableNames;
    }

    /**
     * 获取超级表的时间列
     *
     * @param config
     * @param superTableName
     * @return
     */
    public TDEngineSuperTableRespDTO getTdEngineSuperTableTimeColumn(JSONObject config, String superTableName) {
        Connection connection = getTDEngineConnection(config);
        List<String> timeColumns = Lists.newArrayList();
        List<String> valueColumns = Lists.newArrayList();

        try {
            String dataBaseName = config.containsKey("database") ? config.getString("database") : getDataBaseName(config.getString("url"));
            String sql = String.format(DESC_SUPER_TABLE_SQL, dataBaseName, superTableName);
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                String note = resultSet.getString("note");
                // 跳过标签
                if (StringUtils.equals(note, "TAG")) {
                    continue;
                }
                String type = resultSet.getString("type");
                if (type.equalsIgnoreCase("TIMESTAMP")) {
                    timeColumns.add(resultSet.getString("field"));
                } else if (type.equalsIgnoreCase("INT")
                        || type.equalsIgnoreCase("INT UNSIGNED")
                        || type.equalsIgnoreCase("BIGINT")
                        || type.equalsIgnoreCase("BIGINT UNSIGNED")
                        || type.equalsIgnoreCase("FLOAT")
                        || type.equalsIgnoreCase("DOUBLE")
                        || type.equalsIgnoreCase("SMALLINT")
                        || type.equalsIgnoreCase("SMALLINT UNSIGNED")
                        || type.equalsIgnoreCase("TINYINT")
                        || type.equalsIgnoreCase("TINYINT UNSIGNED")) {
                    valueColumns.add(resultSet.getString("field"));
                }
            }
        } catch (SQLException e) {
            log.error("查询超级表时间列异常", e);
            throw new BusinessException("查询超级表时间列异常");
        }
        return TDEngineSuperTableRespDTO.builder().timeColumns(timeColumns).valueColumns(valueColumns).build();
    }

    /**
     * 根据超级表查询子表列表
     *
     * @param config
     * @param superTableName
     * @return
     */
    public List<String> getTdEngineSubTableNames(JSONObject config, String superTableName) {
        Connection connection = getTDEngineConnection(config);
        List<String> subTableNames = Lists.newArrayList();

        try {
            String dataBaseName = config.containsKey("database") ? config.getString("database") : getDataBaseName(config.getString("url"));
            String sql = String.format(SHOW_CREATE_STABLE_TAGS_SQL, dataBaseName, superTableName);
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                subTableNames.add(resultSet.getString("tbname"));
            }
        } catch (SQLException e) {
            log.error("查询子表列表异常", e);
            throw new BusinessException("查询子表列表异常");
        }
        return subTableNames;
    }

    /**
     * 根据超级表查询tags
     *
     * @param config
     * @param superTableName
     * @return
     */
    public List<BinaryTuple> getTdEngineTagsBySuperTable(JSONObject config, String superTableName) {
        Connection connection = getTDEngineConnection(config);
        List<BinaryTuple> tags = Lists.newArrayList();

        try {
            String dataBaseName = config.containsKey("database") ? config.getString("database") : getDataBaseName(config.getString("url"));
            String sql = String.format(DESC_SUPER_TABLE_SQL, dataBaseName, superTableName);
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                String note = resultSet.getString("note");
                // 跳过非标签
                if (!StringUtils.equals(note, "TAG")) {
                    continue;
                }
                String field = resultSet.getString("field");
                String type = resultSet.getString("type");
                if (type.equalsIgnoreCase("INT")
                        || type.equalsIgnoreCase("INT UNSIGNED")
                        || type.equalsIgnoreCase("BIGINT")
                        || type.equalsIgnoreCase("BIGINT UNSIGNED")
                        || type.equalsIgnoreCase("FLOAT")
                        || type.equalsIgnoreCase("DOUBLE")
                        || type.equalsIgnoreCase("SMALLINT")
                        || type.equalsIgnoreCase("SMALLINT UNSIGNED")
                        || type.equalsIgnoreCase("TINYINT")
                        || type.equalsIgnoreCase("TINYINT UNSIGNED")) {
                    tags.add(BinaryTuple.of(field, "number"));
                } else {
                    tags.add(BinaryTuple.of(field, "string"));
                }
            }
        } catch (SQLException e) {
            log.error("查询超级表时间列异常", e);
            throw new BusinessException("查询超级表时间列异常");
        }
        return tags;
    }

    /**
     * TdEngine智能匹配
     *
     * @param config         配置
     * @param superTableName 超级表
     * @param tagName        标签名
     * @param fieldNames     字段名
     * @return list
     */
    public Map<String, String> getTdEngineIntelligentMatch(JSONObject config, String superTableName, String tagName, List<String> fieldNames) {
        String dataBaseName = config.containsKey("database") ? config.getString("database") : getDataBaseName(config.getString("url"));
        Map<String, String> result = new HashMap<>();
        Map<String, String> tableNameToTagValue = new HashMap<>();
        Map<String, String> tagValueToTableName = new HashMap<>();
        if (CollectionUtil.isEmpty(fieldNames)) {
            return result;
        }
        try (Connection connection = getTDEngineConnection(config);
             PreparedStatement preparedStatement = connection.prepareStatement(SHOW_TAG_VALUE_SQL)) {
            preparedStatement.setString(1, dataBaseName);
            preparedStatement.setString(2, superTableName);
            preparedStatement.setString(3, tagName);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    String tableName = resultSet.getString("table_name");
                    String tagValue = resultSet.getString("tag_value");
                    tableNameToTagValue.put(tableName, tagValue);
                    tagValueToTableName.put(tagValue, tableName);
                }
            }
            for (String fieldName : fieldNames) {
                if (tableNameToTagValue.containsKey(fieldName)) {
                    result.put(fieldName, fieldName);
                } else if (tagValueToTableName.containsKey(fieldName)) {
                    result.put(fieldName, tagValueToTableName.get(fieldName));
                }
            }
        } catch (SQLException e) {
            log.error("TdEngine智能匹配异常", e);
            throw new BusinessException("TdEngine智能匹配异常: " + e.getMessage());
        }
        return result;
    }

    private String getDataBaseName(String url) {
        int fromIndex = url.indexOf("//");
        int start = url.indexOf("/", fromIndex + 2);
        // jdbc:TAOS-RS://192.168.13.113:6041/ai_monitor, 可能没有?符号
        int end = url.indexOf("?") < 0 ? url.length() : url.indexOf("?");
        if (end > start && start > 0) {
            return url.substring(start + 1, end);
        } else {
            throw new BusinessException("数据源url无法获取数据库名称");
        }
    }
}
