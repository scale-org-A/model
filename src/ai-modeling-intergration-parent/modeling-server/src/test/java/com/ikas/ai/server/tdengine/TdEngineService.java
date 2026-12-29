package com.ikas.ai.server.tdengine;

import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import com.ikas.ai.common.utils.IOUtil;
import com.ikas.ai.utils.FileUtil;
import com.taosdata.jdbc.TSDBDriver;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * 惠州项目补录数据
 */
@Slf4j
public class TdEngineService {

    private static final String INSERT_SQL = "INSERT INTO %s VALUES (%d, %s)";
    private static final String INSERT_SQL_APPEND = "(%d, %s)";

    private Connection connection;

    @Before
    public void createConnection() throws Exception {
        String jdbcUrl = "jdbc:TAOS-RS://10.25.50.201:6041/ai_model_prod?user=root&password=taosdata";
        Properties connProps = new Properties();
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_CHARSET, "UTF-8");
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_LOCALE, "en_US.UTF-8");
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_TIME_ZONE, "UTC-8");
        this.connection = DriverManager.getConnection(jdbcUrl, connProps);
        log.info("创建连接：{}", Objects.nonNull(connection));
    }


    /**
     * 插入子表数据
     *
     * @throws Exception
     */
    @Test
    public void insertFileData() throws Exception {
        String file = "D:\\麦杰导出数据2-接入时间-0604\\W3_DCS1_DPU1001_SH0025_AALM1.csv";
        insertData(file);
    }

    /**
     * 插入数据
     */
    private void insertData(String path) throws Exception {
        String tableName = FileUtil.getFileNameWithoutExtension(path);
        List<MMJData> datas = parseCSVFile(path);
        // 一次性插入20000记录
        List<List<MMJData>> parts = Lists.partition(datas, 20000);
        for (List<MMJData> list : parts) {
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < list.size(); i++) {
                MMJData mmjData = list.get(i);
                if (i == 0) {
                    sb.append(String.format(Locale.ENGLISH, INSERT_SQL, tableName, mmjData.getTime(), mmjData.getValue().toString()));
                } else {
                    sb.append(String.format(INSERT_SQL_APPEND, mmjData.getTime(), mmjData.getValue().toString()));
                }
            }
            try (Statement stmt = connection.createStatement()) {
                int rowCount = stmt.executeUpdate(sb.toString());
                log.info("成功插入{}条记录", rowCount);
            }
        }
        log.info("插入子表{}成功，总数量:{}", tableName, datas.size());
    }

    /**
     * 解析csv文件
     *
     * @param filePath
     * @return
     */
    private List<MMJData> parseCSVFile(String filePath) throws IOException {
        CSVFormat format = CSVFormat.DEFAULT.withHeader();
        File file = IOUtil.getFile(filePath);
        String datasetEencoding = IOUtil.codeString(filePath);
        Reader reader = IOUtil.getReader(file, datasetEencoding);
        List<MMJData> datas = Lists.newArrayList();

        try {
            CSVParser csvParser = new CSVParser(reader, format);
            List<CSVRecord> records = csvParser.getRecords();
            datas = records.stream().map(record -> {
                String time = record.get(0);
                long timeStamp;
                if (time.startsWith("T ")) {
                    timeStamp = DateUtil.parse(time.substring(2), "yyyy-MM-dd HH:mm:ss").getTime();
                } else {
                    timeStamp = DateUtil.parse(time, "yyyy-MM-dd HH:mm:ss").getTime();
                }
                return MMJData.builder().time(timeStamp).value(Double.valueOf(record.get(2))).build();
            }).collect(Collectors.toList());

        } finally {
            reader.close();
        }
        return datas;
    }
}
