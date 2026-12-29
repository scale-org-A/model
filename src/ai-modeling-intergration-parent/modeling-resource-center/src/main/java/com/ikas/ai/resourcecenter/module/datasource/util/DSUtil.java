package com.ikas.ai.resourcecenter.module.datasource.util;

import cn.hutool.core.io.CharsetDetector;
import cn.hutool.core.io.FileTypeUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.common.utils.RSAUtils;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDao;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDetailDao;
import com.ikas.ai.resourcecenter.module.datasource.dao.ClickhouseDAO;
import com.ikas.ai.resourcecenter.module.datasource.enums.CHDataTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DirDataSourceAddOrUpdateDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TableDefinitionDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.utils.ConstUtil;
import com.ikas.ai.utils.AuthUtil;
import com.ikas.dataprovider.utils.DBUrlUtil;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.SneakyThrows;
import org.apache.poi.hssf.usermodel.HSSFDataFormatter;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.eventusermodel.XSSFReader;
import org.apache.poi.xssf.eventusermodel.XSSFSheetXMLHandler;
import org.apache.poi.xssf.eventusermodel.XSSFSheetXMLHandler.SheetContentsHandler;
import org.apache.poi.xssf.model.SharedStrings;
import org.apache.poi.xssf.usermodel.XSSFComment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import javax.annotation.Resource;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URI;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.file.Files;
import java.rmi.RemoteException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @desc: 数据源工具
 * @author: wx
 * @date: 2023/7/14 11:40
 * @version: V1.0
 */
@Component
@SuppressWarnings("all")
public class DSUtil implements DisposableBean {
    private static final Logger logger = LoggerFactory.getLogger(DSUtil.class);
    private static final Pattern NUM_PATTERN = Pattern.compile("-?\\d+(\\.\\d+)?");
    private static final Pattern DATE_WITH_TIME_PATTERN = Pattern.compile("\\d{4}[-/]\\d{2}[-/]\\d{2} \\d{2}:\\d{2}:\\d{2}");
    private static final Pattern DATE_ONLY_PATTERN = Pattern.compile("\\d{4}[-/]\\d{2}[-/]\\d{2}");
    private static final Pattern TIME_ONLY_PATTERN = Pattern.compile("\\d{2}:\\d{2}:\\d{2}");
    private static final Pattern EMPTY_COLUMN_PATTERN = Pattern.compile("^,|,,|,$");
    private static final Instant EXCEL_BASE_TIME = Instant.parse("1899-12-30T00:00:00Z");
    private static int WRITE_BATCH_SIZE = 3000;
    private static long BIG_FILE_THRESHOLD = 104857600;

    private static MyMinioClient myMinioClient;
    private static AuthorizationDao authorizationDao;
    private static AuthorizationDetailDao authorizationDetailDao;
    private static final Map<Long, HikariDataSource> CONN_POOL = new HashMap<>();
    private static String privateKey;

    @Resource
    private void setMyMinioClient(MyMinioClient myMinioClient){
        this.myMinioClient = myMinioClient;
    }

    @Resource
    public void setAuthorizationDao(AuthorizationDao authorizationDao) {
        DSUtil.authorizationDao = authorizationDao;
    }

    @Resource
    public void setAuthorizationDetailDao(AuthorizationDetailDao authorizationDetailDao) {
        DSUtil.authorizationDetailDao = authorizationDetailDao;
    }

    @Resource
    public void setWriteBatchSize(@Value("${datasource.merge.batch.size:5000}") int writeBatchSize) {
        DSUtil.WRITE_BATCH_SIZE = writeBatchSize;
    }

    @Resource
    public void setBigFileThreshold(@Value("${datasource.dir.bigfile.size:104857600}") int bigFileThreshold) {
        DSUtil.BIG_FILE_THRESHOLD = bigFileThreshold;
    }

    @Value("${rsa.private.key}")
    public void setPrivateKey(String privateKey) {
        DSUtil.privateKey = privateKey;
    }

    public static String getFileType(MultipartFile filePart) {
        try (InputStream is = filePart.getInputStream()) {
            String typeName = FileTypeUtil.getType(is, filePart.getOriginalFilename());
            // wps编辑过的.xlsx文件与.jar的开头相同,通过扩展名判断
            if ("zip".equals(typeName) || "jar".equals(typeName)) {
                return FileUtil.extName(filePart.getOriginalFilename());
            }
            return typeName;
        } catch (IOException e) {
            throw new RuntimeException("新增Dir数据源：获取文件流异常", e);
        }
    }

    public static CHDataTypeEnum cellVal2CHDataType(Cell cell) {
        CellType cellType = cell.getCellType();
        switch (cellType) {
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    if (cell.getCellStyle().getDataFormat() == 14) {
                        return CHDataTypeEnum.Date32;
                    } else if (cell.getCellStyle().getDataFormat() == 22) {
                        return CHDataTypeEnum.DateTime64;
                    } else {
                        return CHDataTypeEnum.String;
                    }
                }
                return CHDataTypeEnum.Float64;
            case BOOLEAN:
                return CHDataTypeEnum.Bool;
            default:
                String val = getCellValue(cell);
                return cellVal2CHDataType(val, null);
        }
    }

    public static CHDataTypeEnum cellVal2CHDataType(String val, String title) {
        if (StrUtil.isBlank(val)) {
            throw new BusinessException("类别行中不能出现空列");
        }

//        if (title != null) {
//            title = title.toUpperCase();
//            if (title.startsWith("DATETIME")) {
//                return CHDataTypeEnum.DateTime64;
//            } else if (title.startsWith("DATE")) {
//                return CHDataTypeEnum.Date32;
//            } else if (title.startsWith("TIME")) {
//                return CHDataTypeEnum.TIME;
//            }
//        }

        if (NUM_PATTERN.matcher(val).matches()) {
            return CHDataTypeEnum.Float64;
        } else if (DATE_WITH_TIME_PATTERN.matcher(val).matches()) {
            return CHDataTypeEnum.DateTime64;
        } else if (DATE_ONLY_PATTERN.matcher(val).matches()) {
            return CHDataTypeEnum.Date32;
        }
        return CHDataTypeEnum.String;
    }

    public static String getCellValue(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    String dateStr;
                    LocalDateTime localDateTime = cell.getLocalDateTimeCellValue();
                    if (cell.getCellStyle().getDataFormat() == 14) {
                        dateStr = localDateTime.format(ConstUtil.DATE_FORMATTER);
                    } else if (cell.getCellStyle().getDataFormat() == 22) {
                        dateStr = localDateTime.format(ConstUtil.DATE_TIME_FORMATTER);
                    } else if (cell.getCellStyle().getDataFormat() == 21) {
                        dateStr = localDateTime.format(ConstUtil.TIME_FORMATTER);
                    } else {
                        throw new RuntimeException("日期格式错误!!!");
                    }
                    return dateStr;
                }
                return cell.getNumericCellValue() + "";
            case BOOLEAN:
                return cell.getBooleanCellValue() + "";
            case STRING:
                return cell.getStringCellValue();
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
    //写入csv文件到数据库中
    public static void writeCSV2Database(ClickhouseDAO clickhouseDAO, JSONObject fileObject, String clickhouseCluster, String databaseName, String localTableName, String clusterTableName, int insertBatchSize) {
        String bucket = fileObject.getString("bucket");
        String objectName = fileObject.getString("objectName");
        try (InputStream inputstream = myMinioClient.getInputstream(bucket, objectName)){
            //CHDataTypeEnum[] types = createCHTable(clickhouseDAO, inputstream, clickhouseCluster, databaseName, localTableName, clusterTableName);
            //writeCSV2Database(clickhouseDAO, inputstream, clusterTableName, insertBatchSize, types);
            handleCSV2Database(clickhouseDAO, inputstream, clickhouseCluster, databaseName, localTableName, clusterTableName, insertBatchSize);
        } catch (Exception e){
            e.printStackTrace();
            throw new BusinessException("系统异常," + e.getMessage());
        }
    }

    //TODO 待开发
    public static void writeExcel2Database(ClickhouseDAO clickhouseDAO, JSONObject fileObject, String clickhouseCluster, String databaseName, String localTableName, String clusterTableName, int insertBatchSize){
        CHDataTypeEnum[] types;
        try (InputStream inputstream = myMinioClient.getInputstream(fileObject.getString("bucket"), fileObject.getString("objectName"))) {
            BufferedReader bufferedReader = null;
            //types = createCHTable(clickhouseDAO, bufferedReader, clickhouseCluster, databaseName, localTableName, clusterTableName);
            //writeCSV2Database(clickhouseDAO, bufferedReader, clusterTableName, insertBatchSize, types);
            handleExcel2Database(clickhouseDAO, inputstream, clickhouseCluster, databaseName, localTableName, clusterTableName, insertBatchSize);
        } catch (Exception e){
            e.printStackTrace();
            throw new BusinessException("系统异常," + e.getMessage());
        }
    }


    public static void writeCSV2Database(ClickhouseDAO clickhouseDAO, MultipartFile filePart, String clickhouseCluster, String databaseName, String localTableName, String clusterTableName, int insertBatchSize) throws IOException {
        CHDataTypeEnum[] types;
        Charset charset = CharsetDetector.detect(filePart.getInputStream());
        if (Objects.isNull(charset)){
            throw new BusinessException("无法识别文件编码");
        }
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(filePart.getInputStream(), charset))) {
            types = createCHTable(clickhouseDAO, bufferedReader, clickhouseCluster, databaseName, localTableName, clusterTableName);
        }
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(filePart.getInputStream(), charset))) {
            writeCSV2Database(clickhouseDAO, bufferedReader, clusterTableName, insertBatchSize, types);
        }
    }

    public static void writeCSV2Database(ClickhouseDAO clickhouseDAO, File file, String clickhouseCluster, String databaseName, String localTableName, String clusterTableName, int insertBatchSize) throws IOException {
        CHDataTypeEnum[] types;
        Charset charset = CharsetDetector.detect(file);
        if (Objects.isNull(charset)){
            throw new BusinessException("无法识别文件编码");
        }
        try (BufferedReader bufferedReader = Files.newBufferedReader(file.toPath(), charset)) {
            types = createCHTable(clickhouseDAO, bufferedReader, clickhouseCluster, databaseName, localTableName, clusterTableName);
        }
        try (BufferedReader bufferedReader = Files.newBufferedReader(file.toPath(), charset)) {
            writeCSV2Database(clickhouseDAO, bufferedReader, clusterTableName, insertBatchSize, types);
        }
    }

    private static ByteArrayInputStream getIntputStream(InputStream inputstream) throws IOException{
        // 将输入流的内容读入 ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputstream.read(buffer)) != -1) {
            baos.write(buffer, 0, bytesRead);
        }
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        return bais;
    }

    //合并处理csv文件
    public static void handleCSV2Database(ClickhouseDAO clickhouseDAO, InputStream inputstream, String clickhouseCluster, String databaseName, String localTableName, String clusterTableName, int insertBatchSize) throws IOException {
        String line;
        String titleLine = null;
        String typeLine = null;
        CHDataTypeEnum[] types = null;
        int i = 0;
        ByteArrayInputStream bais = getIntputStream(inputstream);
        Charset charset = CharsetDetector.detect(bais);
        bais.reset();
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(bais, charset))) {
            while ((line = bufferedReader.readLine()) != null) {
                if (i == 0) {
                    titleLine = line;
                    i++;
                    continue;
                }
                if (!hasEmptyColumn(line)) {
                    typeLine = line;
                    break;
                }
                i++;
            }
            if (StrUtil.hasBlank(titleLine, typeLine)) {
                throw new RemoteException("标题行对应的某列值全为空，导致数据库表字段类型确定不了");
            }
            types = createCHTable(clickhouseDAO, titleLine, typeLine, clickhouseCluster, databaseName, localTableName, clusterTableName);
        }

        String line1;
        int num = 0, batchSize = 0;
        StringBuilder sbf = new StringBuilder();
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(bais, charset))){
            while ((line1 = bufferedReader.readLine()) != null) {
                if (num > 0) {
                    sbf.append(rowToInsertVal(types, line1, num));
                    if (++batchSize >= insertBatchSize) {
                        clickhouseDAO.insertValues(clusterTableName, sbf.substring(0, sbf.length() - 1));
                        sbf.setLength(0);
                        batchSize = 0;
                    }
                }
                num++;
            }
            if (sbf.length() > 0) {
                clickhouseDAO.insertValues(clusterTableName, sbf.substring(0, sbf.length() - 1));
            }
        } finally {
            if(bais != null){
                bais.close();
            }
        }
    }

    //合并处理excel文件
    public static void handleExcel2Database(ClickhouseDAO clickhouseDAO, InputStream inputstream, String clickhouseCluster, String databaseName, String localTableName, String clusterTableName, int insertBatchSize) throws IOException {

    }

    public static CHDataTypeEnum[] createCHTable(ClickhouseDAO clickhouseDAO, BufferedReader bufferedReader, String clickhouseCluster, String databaseName, String localTableName, String clusterTableName) throws IOException {
        String line;
        String titleLine = null;
        String typeLine = null;
        int i = 0;
        while ((line = bufferedReader.readLine()) != null) {
            if (i == 0) {
                titleLine = line;
                i++;
                continue;
            }
            if (!hasEmptyColumn(line)) {
                typeLine = line;
                break;
            }
            i++;
        }
        if (StrUtil.hasBlank(titleLine, typeLine)) {
            throw new RemoteException("标题行对应的某列值全为空，导致数据库表字段类型确定不了");
        }
        return createCHTable(clickhouseDAO, titleLine, typeLine, clickhouseCluster, databaseName, localTableName, clusterTableName);
    }

    public static void writeCSV2Database(ClickhouseDAO clickhouseDAO, BufferedReader bufferedReader, String clusterTableName, int insertBatchSize, CHDataTypeEnum[] types) throws IOException {
        String line;
        int i = 0, batchSize = 0;
        StringBuilder sbf = new StringBuilder();
        while ((line = bufferedReader.readLine()) != null) {
            if (i > 0) {
                sbf.append(rowToInsertVal(types, line, i));
                if (++batchSize >= insertBatchSize) {
                    clickhouseDAO.insertValues(clusterTableName, sbf.substring(0, sbf.length() - 1));
                    sbf.setLength(0);
                    batchSize = 0;
                }
            }
            i++;
        }
        if (sbf.length() > 0) {
            clickhouseDAO.insertValues(clusterTableName, sbf.substring(0, sbf.length() - 1));
        }
    }

    public static void writeCSV2Database(ClickhouseDAO clickhouseDAO, BufferedReader bufferedReader, String clickhouseCluster, String databaseName, String localTableName, String clusterTableName, int insertBatchSize) throws IOException {
        int i = 0, batchSize = 0;
        StringBuilder sbf = new StringBuilder();
        String titleLine = null;
        String typeLine = null;
        String line;
        CHDataTypeEnum[] types = null;
        while ((line = bufferedReader.readLine()) != null) {
            if (i == 0) {
                titleLine = line;
                i++;
                continue;
            }

            if (i == 1) {
                typeLine = line;
                types = createCHTable(clickhouseDAO, titleLine, typeLine, clickhouseCluster, databaseName, localTableName, clusterTableName);
            }

            sbf.append(rowToInsertVal(types, line, i));
            if (++batchSize >= insertBatchSize) {
                clickhouseDAO.insertValues(clusterTableName, sbf.substring(0, sbf.length() - 1));
                sbf = new StringBuilder();
                batchSize = 0;
            }
            i++;
        }

        if (StrUtil.hasBlank(titleLine, typeLine)) {
            throw new BusinessException("导入CSV文件必须包含标题行和数据行");
        }

        if (sbf.length() > 0) {
            clickhouseDAO.insertValues(clusterTableName, sbf.substring(0, sbf.length() - 1));
        }
    }

    public static void writeXLSX2Database(ClickhouseDAO clickhouseDAO, MultipartFile filePart, String clickhouseCluster, String databaseName, String localTableName, String clusterTableName, int insertBatchSize) throws IOException {
        if (filePart.getSize() >= BIG_FILE_THRESHOLD) {
            CHDataTypeEnum[] types = null;
            try (InputStream inputStream = filePart.getInputStream()) {
                SheetContentsHandler handler = new TableSheetContentsHandler(clickhouseDAO, clickhouseCluster, databaseName, localTableName, clusterTableName);
                parseBigXlsx(inputStream, handler);
            } catch (TableParseFinishedInterrupt e) {
                types = e.types;
            }
            try (InputStream inputStream = filePart.getInputStream()) {
                SheetContentsHandler handler = new DateSheetContentsHandler(clickhouseDAO, clusterTableName, insertBatchSize, types);
                parseBigXlsx(inputStream, handler);
            }
        } else {
            try (InputStream inputStream = filePart.getInputStream(); Workbook workbook = WorkbookFactory.create(inputStream)) {
                int batchSize = 0;
                Sheet sheet = workbook.getSheetAt(0);
                StringBuilder sbf = new StringBuilder();

                // 创建clickhouse对应表
                Row titleRow = sheet.getRow(0);
                Row typeRow = sheet.getRow(1);
                CHDataTypeEnum[] types = createCHTable(clickhouseDAO, titleRow, typeRow, clickhouseCluster, databaseName, localTableName, clusterTableName);

                int cellNum = titleRow.getLastCellNum();

                for (Row row : sheet) {
                    if (row == null || row.getRowNum() == 0) {
                        continue;
                    }
                    sbf.append(rowToInsertVal(types, row, cellNum));
                    if (++batchSize >= insertBatchSize) {
                        clickhouseDAO.insertValues(clusterTableName, sbf.substring(0, sbf.length() - 1));
                        sbf = new StringBuilder();
                        batchSize = 0;
                    }
                }
                if (sbf.length() > 0) {
                    clickhouseDAO.insertValues(clusterTableName, sbf.substring(0, sbf.length() - 1));
                }
            }
        }
    }

    public static CHDataTypeEnum[] createCHTable(ClickhouseDAO clickhouseDAO, String titleLine, String typeLine, String clickhouseCluster, String databaseName, String localTableName, String clusterTableName) {
        String[] columns = titleLine.split(",", -1);
        String[] typeSplit = typeLine.split(",", -1);
        int length = typeSplit.length;
        if (columns.length != length) {
            throw new RuntimeException("标题行与类型行的列数量不一致，不能用于表创建");
        }
        CHDataTypeEnum[] types = new CHDataTypeEnum[length];
        for (int i = 0; i < length; i++) {
            types[i] = cellVal2CHDataType(typeSplit[i], columns[i]);
        }
        createCHTable(clickhouseDAO, columns, types, clickhouseCluster, databaseName, localTableName, clusterTableName);
        return types;
    }

    public static void createCHTable(ClickhouseDAO clickhouseDAO, String[] columns, CHDataTypeEnum[] types, String clickhouseCluster, String databaseName, String localTableName, String clusterTableName) {
        TableDefinitionDTO definition = new TableDefinitionDTO();
        definition.setCluster(clickhouseCluster);
        definition.setDatabase(databaseName);
        definition.setLocalTableName(localTableName);
        definition.setClusterTableName(clusterTableName);
        definition.addColumnDefine("id_", CHDataTypeEnum.UInt32);
        if (ArrayUtil.isEmpty(types)) {
            definition.addColumnDefines(columns);
        } else {
            for (int i = 0; i < columns.length; i++) {
                definition.addColumnDefine(columns[i], types[i]);
            }
        }
        definition.setPrimaryKey("id_");
        definition.setOrderBy("id_");
        clickhouseDAO.createLocalTable(definition);
        clickhouseDAO.createClusterTable(definition);
    }

    public static CHDataTypeEnum[] createCHTable(ClickhouseDAO clickhouseDAO, Row titleRow, Row typeRow, String clickhouseCluster, String databaseName, String localTableName, String clusterTableName) {
        int cellNum = titleRow.getLastCellNum();
        if (cellNum == -1 || cellNum != typeRow.getLastCellNum()) {
            throw new BusinessException("xlsx头两行不能为空，且列数必须一致");
        }
        String[] columns = new String[cellNum];
        CHDataTypeEnum[] types = new CHDataTypeEnum[cellNum];

        for (int i = 0; i < cellNum; i++) {
            Cell titleCell = titleRow.getCell(i);
            if (titleCell == null) {
                throw new BusinessException("xlsx标题行中不能出现空列");
            }
            if (titleCell.getCellType() != CellType.STRING) {
                throw new BusinessException("xlsx标题行列类型必须是字符串类型，第" + i + "列格式错误");
            }
            Cell typeCell = typeRow.getCell(i);
            if (typeCell == null) {
                throw new BusinessException("xlsx类别行中不能出现空列");
            }
            columns[i] = titleCell.getStringCellValue();
            types[i] = DSUtil.cellVal2CHDataType(typeCell);
        }
        createCHTable(clickhouseDAO, columns, types, clickhouseCluster, databaseName, localTableName, clusterTableName);
        return types;
    }

    public static String rowToInsertVal(CHDataTypeEnum[] types, Row row, int cellNum) {
        StringBuilder sbf = new StringBuilder("(");
        sbf.append(row.getRowNum());
        for (int i = 0; i < cellNum; i++) {
            Cell cell = row.getCell(i);
            String cellVal = DSUtil.getCellValue(cell);
            CHDataTypeEnum type = types[i];
            appendCellVal(type, cellVal, sbf);
        }
        sbf.append("),");
        return sbf.toString();
    }

    private static String rowToInsertVal(CHDataTypeEnum[] types, String line, int rowNum) {
        StringBuilder sbf = new StringBuilder();
        sbf.append("(").append(rowNum);
        String[] split = line.split(",");
        int length = types.length;
        int size = split.length;
        for (int i = 0; i < length; i++) {
            CHDataTypeEnum type = types[i];
            String val = size > i ? split[i] : null;
            // 过滤掉日期为空的
            if (type == CHDataTypeEnum.DateTime64 && StrUtil.isBlank(val)) {
                return "";
            }
            appendCellVal(type, val, sbf);
        }
        sbf.append("),");
        return sbf.toString();
    }

    private static void appendCellVal(CHDataTypeEnum type, String val, StringBuilder sbf) {
        if (StrUtil.isBlank(val)) {
            sbf.append(",null");
        } else {
            val = val.replaceAll("'", "\\\\'");
            switch (type) {
                case String:
//                    sbf.append(",'").append(val).append("'");
//                    break;
                case Date32:
//                    val = convertCellTimeValueToDateTime(val, DATE_FORMATTER);
//                    sbf.append(",'").append(val).append("'");
//                    break;
                case DateTime64:
//                    val = convertCellTimeValueToDateTime(val, DATE_TIME_FORMATTER);
//                    sbf.append(",'").append(val).append("'");
//                    break;
//                case TIME:
//                    val = convertCellTimeValueToDateTime(val, TIME_FORMATTER);
                    sbf.append(",'").append(val).append("'");
                    break;
                default:
                    sbf.append(",").append(val);
                    break;
            }
        }
    }

    public static String getLocalTableName(String tableName) {
        return tableName + "_local";
    }

    public static boolean checkUrlAvailability(String urlStr, HttpMethod method) {
        boolean isOk = false;
        if (urlStr.startsWith("http")) {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(urlStr);
                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(1500);
                if (method != null) connection.setRequestMethod(method.name());
                if (connection.getResponseCode() == 200) {
                    isOk = true;
                }
            } catch (Exception e) {
                logger.warn("地址检测异常, {}: {}", urlStr, e.getMessage());
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        } else {
            try {
                URI uri = new URI(urlStr);
                String host = uri.getHost();
                int port = uri.getPort();
                if (port < 0) {
                    if (urlStr.startsWith("rtsp")) {
                        port = 554;
                    } else if (urlStr.startsWith("rtmp")) {
                        port = 1935;
                    }
                }
                try (Socket socket = new Socket(host, port)) {
                    isOk = true;
                }
            } catch (Exception e) {
                logger.warn("地址检测异常, {}: {}", urlStr, e.getMessage());
            }
        }
        return isOk;
    }

    public static void removeDSAuthorization(Long objectId) {
        Long tenantId = AuthUtil.getTenantId();
        authorizationDetailDao.removeByTenantObj(objectId, tenantId);
        authorizationDao.removeByTenantObj(objectId, tenantId);
    }

    public static void mergeBigXlsxOrCsv(InputStream[] ins, String[] types, File mergedFile, String[] mergeTitle) {
        if (ins == null || types == null || mergedFile == null || ins.length != types.length) {
            throw new RuntimeException("合并xlsx或csv方法传入参数异常");
        }
        LocalDateTime start = LocalDateTime.now();
        int count = ins.length;

        AtomicReferenceArray<MergeBatchData> cells = new AtomicReferenceArray<>(count);
        AtomicInteger completed = new AtomicInteger(0);
        AtomicBoolean loopSwitch = new AtomicBoolean(false);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(mergedFile))) {
            final int mergeType = mergeTitle != null ? 2 : 1;
            if (mergeType == 2) {
                writer.write(ArrayUtil.join(mergeTitle, ","));
                writer.write("\r\n");
            }
            CyclicBarrier barrier = new CyclicBarrier(count, () -> {
                if (completed.get() == count) {
                    loopSwitch.set(true);
                    return;
                }

                int row = 0;
                for (int i = 0; i < count; i++) {
                    MergeBatchData mergeBatchData = cells.get(i);
                    row = Math.max(row, mergeBatchData.data.size());
                }

                if (logger.isDebugEnabled()) logger.debug("write {} line to file ===>", row);

                int j = 0;
                StringBuilder sbf = new StringBuilder();
                while (j < row) {
                    for (int i = 0; i < count; i++) {
                        MergeBatchData mergeBatchData = cells.get(i);
                        List<String> list = mergeBatchData.data;
                        String data;
                        if (list.size() > j) {
                            data = list.get(j);
                        } else {
                            String[] empty = new String[mergeBatchData.cellCount];
                            Arrays.fill(empty, "");
                            data = ArrayUtil.join(empty, ",") + ",";
                        }
                        sbf.append(data);
                    }
                    try {
                        if (sbf.length() > 0) {
                            String line = sbf.substring(0, sbf.length() - 1);
                            writer.write(line);
                            writer.write("\r\n");
                        }
                    } catch (IOException e) {
                        throw new RuntimeException("合并文件写入内容异常", e);
                    }
                    sbf.setLength(0);
                    j++;
                }

                if (logger.isDebugEnabled()) logger.debug("<==== write {} line to file done", j);
            });

            CompletableFuture<Void>[] futures = new CompletableFuture[count];
            ExecutorService executorService = new ThreadPoolExecutor(count, count, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(count));
            for (int i = 0; i < count; i++) {
                InputStream in = ins[i];
                CompletableFuture<Void> future;
                final int idx = i;
                if ("csv".equals(types[i])) {
                    future = CompletableFuture.supplyAsync(() -> {
                        parseBigCsv(in, new MergeCSVMergeSheetContentsHandler(cells, barrier, completed, loopSwitch, mergeType, count, idx));
                        return null;
                    }, executorService);
                } else {
                    future = CompletableFuture.supplyAsync(() -> {
                        parseBigXlsx(in, new MergeXLSXMergeSheetContentsHandler(cells, barrier, completed, loopSwitch, mergeType, count, idx));
                        return null;
                    }, executorService);
                }
                futures[i] = future;
            }
            executorService.shutdown();

            CompletableFuture.anyOf(futures).exceptionally(t -> {
                executorService.shutdownNow();
                logger.error("合并超大文件异常", t);
                return null;
            }).join();

            CompletableFuture.allOf(futures)
                    .thenAccept(v -> logger.info("合并超大文件完成，耗时：{}毫秒", Duration.between(start, LocalDateTime.now()).toMillis()))
                    .join();

        } catch (IOException e) {
            throw new RuntimeException("合并超大文件异常", e);
        }
    }

    @SneakyThrows
    public static void parseBigXlsx(InputStream is, SheetContentsHandler handler) {
        if (logger.isDebugEnabled()) {
            if (handler instanceof MergeXLSXMergeSheetContentsHandler) {
                MergeXLSXMergeSheetContentsHandler h = (MergeXLSXMergeSheetContentsHandler) handler;
                logger.debug("{}: start handle", h.idx);
            }
        }
        OPCPackage opcPackage = OPCPackage.open(is);
        XSSFReader xssfReader = new XSSFReader(opcPackage);
        SharedStrings sharedStrings = xssfReader.getSharedStringsTable();

        XMLReader xmlReader = XMLReaderFactory.createXMLReader();
        XSSFSheetXMLHandler contentHandler = new XSSFSheetXMLHandler(null, sharedStrings, handler, new HSSFDataFormatter(), false);
        xmlReader.setContentHandler(contentHandler);

        XSSFReader.SheetIterator sheetIterator = (XSSFReader.SheetIterator) xssfReader.getSheetsData();
        if (sheetIterator.hasNext()) {
            try (InputStream sheetInputStream = sheetIterator.next()) {
                xmlReader.parse(new InputSource(sheetInputStream));
            }
        }
    }

    public static long countBigXlsx(InputStream is) {
        CountSheetContentsHandler handler = new CountSheetContentsHandler();
        parseBigXlsx(is, handler);
        return handler.getCount();
    }

    public static List<List<Object>> listBigXlsx(InputStream is, long page, int size) {
        List<List<Object>> list = new ArrayList<>();
        SheetContentsHandler handler = new Line2ListSheetContentsHandler(list, page, size);
        try {
            parseBigXlsx(is, handler);
        } catch (TableParseFinishedInterrupt e) {
        }
        return list;
    }

    public static List<List<Object>> listBigCSV(InputStream is, long page, int size) throws IOException {
        List<List<Object>> list = new ArrayList<>();
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            long offset = (page - 1) * size;
            long idx = 0;
            int length = 0;
            while ((line = bufferedReader.readLine()) != null) {
                if (idx++ < offset) continue;
                list.add(Arrays.asList(line.split(",")));
                if (++length == size) break;
            }
            return list;
        }
    }

    @SneakyThrows
    public static void parseBigCsv(InputStream is, SheetContentsHandler handler) {
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(is, "GBK"))) {
            String line;
            int i = 0;
            while ((line = bufferedReader.readLine()) != null) {
                handler.cell(null, line, null);
                handler.endRow(i++);
            }
            handler.endSheet();
        }
    }

    public static Connection getConnection(DataSource dataSource) throws SQLException {
        if (dataSource.getType() != DataSourceTypeEnum.JDBC) {
            throw new BusinessException("获取数据库连接异常：非JDBC数据源");
        }
        if (StrUtil.hasBlank(dataSource.getSubType(), dataSource.getConfig())) {
            throw new BusinessException("获取数据库连接异常：数据库类型或者配置为空");
        }
        HikariDataSource hikariDataSource = CONN_POOL.computeIfAbsent(dataSource.getId(), k -> {
            JSONObject config = JSONObject.parseObject(dataSource.getConfig());
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setDriverClassName(config.getString("driverClass"));
            String url = config.getString("url");
            if (DBUrlUtil.checkUrl(url)) {
                List<String> urls = DBUrlUtil.handleUrl(url);
                Random random = new Random();
                int i = random.nextInt(urls.size());
                url = (String) urls.get(i);
            }
            hikariConfig.setJdbcUrl(url);
            hikariConfig.setUsername(config.getString("user"));
            hikariConfig.setPassword(RSAUtils.decode(config.getString("password"), privateKey));
            hikariConfig.setMinimumIdle(2);
            hikariConfig.setMaximumPoolSize(100);
            hikariConfig.setPoolName(dataSource.getId() + dataSource.getSubType());
            return new HikariDataSource(hikariConfig);
        });
        return hikariDataSource.getConnection();
    }

    @Override
    public void destroy() throws Exception {
        CONN_POOL.forEach((k, v) -> v.close());
    }

    private static class MergeCSVMergeSheetContentsHandler extends AbstractMergeSheetContentsHandler {

        public MergeCSVMergeSheetContentsHandler(AtomicReferenceArray<MergeBatchData> cells, CyclicBarrier barrier, AtomicInteger completed, AtomicBoolean loopSwitch, int mergeType, int count, int idx) {
            super(cells, barrier, completed, loopSwitch, mergeType, count, idx);
        }

        @Override
        public void startRow(int rowNum) {
        }

        @Override
        public void endRow(int rowNum) {
            if (rowNum == 0) {
                String line = rows.get(0);
                initCellCount(line.substring(0, line.length() - 1));
            }
            try {
                if ((rowNum - offset) >= WRITE_BATCH_SIZE) {
                    if (logger.isDebugEnabled()) logger.debug("{}: handler row: {}", idx, rowNum);
                    offset = rowNum;
                    barrier.await();
                    initRows();
                }
            } catch (InterruptedException | BrokenBarrierException e) {
                throw new RuntimeException("解析超大CSV停顿异常", e);
            }
        }

        @Override
        public void cell(String cellReference, String formattedValue, XSSFComment comment) {
            if (mergeType == 2) {
                String[] split = formattedValue.split(",", -1);
                if (split.length != 2) {
                    throw new RuntimeException("合并方式与文件格式不匹配");
                }
                if (idx > 0) {
                    formattedValue = split[1];
                }
            }
            rows.add(formattedValue + ",");
        }
    }

    private static class MergeXLSXMergeSheetContentsHandler extends AbstractMergeSheetContentsHandler {

        private final StringBuilder sbf = new StringBuilder();

        public MergeXLSXMergeSheetContentsHandler(AtomicReferenceArray<MergeBatchData> cells, CyclicBarrier barrier, AtomicInteger completed, AtomicBoolean loopSwitch, int mergeType, int count, int idx) {
            super(cells, barrier, completed, loopSwitch, mergeType, count, idx);
        }

        @Override
        public void startRow(int rowNum) {
            sbf.setLength(0);
            columnIdx = 0;
        }

        @Override
        public void endRow(int rowNum) {
            try {
                String line;
                if (rowNum == 0) {
                    line = sbf.toString();
                    initCellCount(line.substring(0, line.length() - 1));
                } else {
                    fillEmptyCell(sbf, column);
                    line = sbf.toString();
                }
                if (mergeType == 2) {
                    String[] split = line.split(",", -1);
                    if (split.length != 3) {
                        throw new RuntimeException("合并方式与文件格式不匹配");
                    }
                    if (idx > 0) {
                        line = split[1] + ",";
                    }
                }
                rows.add(line);
                if ((rowNum - offset) >= WRITE_BATCH_SIZE) {
                    if (logger.isDebugEnabled()) logger.debug("{}: handler row: {}", idx, rowNum);
                    offset = rowNum;
                    barrier.await();
                    initRows();
                }
            } catch (InterruptedException | BrokenBarrierException e) {
                throw new RuntimeException("解析超大xlsx停顿异常", e);
            }
        }

        @Override
        public void cell(String cellReference, String formattedValue, XSSFComment comment) {
            fillEmptyCell(sbf, cellReference);
            sbf.append(formattedValue).append(",");
            columnIdx++;
        }

    }

    private static abstract class AbstractMergeSheetContentsHandler implements SheetContentsHandler {
        protected final AtomicReferenceArray<MergeBatchData> cells;
        protected final CyclicBarrier barrier;
        protected final AtomicInteger completed;
        protected final AtomicBoolean loopSwitch;
        protected final int mergeType;
        protected final int count;
        protected final int idx;
        protected int offset;
        protected int columnIdx;
        protected int column;

        protected List<String> rows;

        public AbstractMergeSheetContentsHandler(AtomicReferenceArray<MergeBatchData> cells, CyclicBarrier barrier, AtomicInteger completed, AtomicBoolean loopSwitch, int mergeType, int count, int idx) {
            this.cells = cells;
            this.barrier = barrier;
            this.completed = completed;
            this.loopSwitch = loopSwitch;
            this.mergeType = mergeType;
            this.count = count;
            this.idx = idx;
            cells.set(idx, new MergeBatchData());
            initRows();
        }

        @Override
        public void endSheet() {
            try {
                if (logger.isDebugEnabled()) logger.debug("{} endSheet", idx);
                barrier.await();
                initRows();
                completed.incrementAndGet();
                while (completed.get() <= count) {
                    if (logger.isDebugEnabled()) logger.debug("{} 完成文件解析，等待其他线程完成", idx);
                    barrier.await(10, TimeUnit.SECONDS);
                    if (loopSwitch.get()) {
                        break;
                    }
                }
                logger.info("{} 完成文件解析，FINISH", idx);
            } catch (InterruptedException | BrokenBarrierException | TimeoutException e) {
                throw new RuntimeException(e);
            }
        }

        protected void initRows() {
            this.rows = new ArrayList<>(WRITE_BATCH_SIZE);
            MergeBatchData mergeBatchData = cells.get(idx);
            mergeBatchData.data = rows;
        }

        protected void initCellCount(String titleLine) {
            MergeBatchData mergeBatchData = cells.get(idx);
            if (mergeType == 2) {
                mergeBatchData.cellCount = 2;
            } else {
                if (StrUtil.isBlank(titleLine)) {
                    mergeBatchData.cellCount = 0;
                } else {
                    String[] split = titleLine.split(",");
                    mergeBatchData.cellCount = split.length;
                }
            }
            column = mergeBatchData.cellCount;
        }

        protected void fillEmptyCell(StringBuilder sbf, String cellReference) {
            CellReference cellRef = new CellReference(cellReference);
            int end = cellRef.getCol();
            fillEmptyCell(sbf, end);
        }

        protected void fillEmptyCell(StringBuilder sbf, int end) {
            for (; columnIdx < end; columnIdx++) {
                sbf.append(",");
            }
        }
    }

    private static class TableSheetContentsHandler implements SheetContentsHandler {

        private final ClickhouseDAO clickhouseDAO;
        private final String clickhouseCluster;
        private final String databaseName;
        private final String localTableName;
        private final String clusterTableName;

        private final StringBuilder sbf = new StringBuilder();
        private String titleLine;
        private String typeLine;
        private int columnIdx;

        public TableSheetContentsHandler(ClickhouseDAO clickhouseDAO, String clickhouseCluster, String databaseName, String localTableName, String clusterTableName) {
            this.clickhouseDAO = clickhouseDAO;
            this.clickhouseCluster = clickhouseCluster;
            this.databaseName = databaseName;
            this.localTableName = localTableName;
            this.clusterTableName = clusterTableName;
        }

        @Override
        public void startRow(int rowNum) {
            sbf.setLength(0);
            columnIdx = 0;
        }

        @Override
        public void endRow(int rowNum) {
            String line = sbf.substring(0, sbf.length() - 1);
            if (rowNum == 0) {
                titleLine = line;
                if (hasEmptyColumn(titleLine)) {
                    throw new RuntimeException("标题行不能出现空列");
                }
            } else if (!hasEmptyColumn(line)) {
                typeLine = line;
                CHDataTypeEnum[] types = createCHTable(clickhouseDAO, titleLine, typeLine, clickhouseCluster, databaseName, localTableName, clusterTableName);
                throw new TableParseFinishedInterrupt(types);
            }
        }

        @Override
        public void cell(String cellReference, String formattedValue, XSSFComment comment) {
            columnIdx = DSUtil.fillNull(sbf, columnIdx, cellReference);
            sbf.append(formattedValue).append(",");
            columnIdx++;
        }
    }

    private static class DateSheetContentsHandler implements SheetContentsHandler {

        private final ClickhouseDAO clickhouseDAO;
        private final String clusterTableName;
        private final int insertBatchSize;
        private final CHDataTypeEnum[] types;

        private final StringBuilder sbf = new StringBuilder();
        private final StringBuilder line = new StringBuilder();
        private int batchSize = 0;
        private int columnIdx = 0;

        public DateSheetContentsHandler(ClickhouseDAO clickhouseDAO, String clusterTableName, int insertBatchSize, CHDataTypeEnum[] types) {
            this.clickhouseDAO = clickhouseDAO;
            this.clusterTableName = clusterTableName;
            this.insertBatchSize = insertBatchSize;
            this.types = types;
        }

        @Override
        public void startRow(int rowNum) {
            columnIdx = 0;
            line.setLength(0);
            line.append("(").append(rowNum);
        }

        @Override
        public void endRow(int rowNum) {
            columnIdx = DSUtil.fillNull(line, columnIdx, types.length);
            line.append("),");
            if (rowNum > 0) {
                sbf.append(line);
                if (batchSize++ >= insertBatchSize) {
                    clickhouseDAO.insertValues(clusterTableName, sbf.substring(0, sbf.length() - 1));
                    sbf.setLength(0);
                    batchSize = 0;
                }
            }
        }

        @Override
        public void cell(String cellReference, String formattedValue, XSSFComment comment) {
            columnIdx = DSUtil.fillNull(line, columnIdx, cellReference);
            if (columnIdx < types.length) {
                CHDataTypeEnum type = types[columnIdx++];
                appendCellVal(type, formattedValue, line);
            }
        }

        @Override
        public void endSheet() {
            if (sbf.length() > 0) {
                clickhouseDAO.insertValues(clusterTableName, sbf.substring(0, sbf.length() - 1));
            }
        }
    }

    private static class CountSheetContentsHandler implements SheetContentsHandler {

        private long count;

        @Override
        public void startRow(int rowNum) {
            count++;
        }

        @Override
        public void endRow(int rowNum) {

        }

        @Override
        public void cell(String cellReference, String formattedValue, XSSFComment comment) {

        }

        @Override
        public void endSheet() {        }

        public long getCount() {
            return count;
        }
    }

    private static class Line2ListSheetContentsHandler implements SheetContentsHandler {

        private final List<List<Object>> list;
        private final StringBuilder line = new StringBuilder();
        private final int size;
        private final long offset;
        private int columnIdx = 0;
        private int rowIdx = 0;
        private int length = 0;

        public Line2ListSheetContentsHandler(List<List<Object>> list, long page, int size) {
            this.list = list;
            this.size = size;
            this.offset = (page - 1) * size;
        }

        @Override
        public void startRow(int rowNum) {
            if (rowIdx < offset) return;
            columnIdx = 0;
            line.setLength(0);
        }

        @Override
        public void endRow(int rowNum) {
            if (rowIdx++ < offset) return;
            list.add(Arrays.asList(line.substring(0, line.length() - 1).split(",")));
            length++;
            if (length >= size) {
                throw new TableParseFinishedInterrupt(null);
            }
        }

        @Override
        public void cell(String cellReference, String formattedValue, XSSFComment comment) {
            if (rowIdx < offset) return;
            columnIdx = DSUtil.fillEmpty(line, columnIdx, cellReference);
            line.append(formattedValue).append(",");
            columnIdx++;
        }

    }

    private static class TableParseFinishedInterrupt extends RuntimeException {

        private CHDataTypeEnum[] types;

        public TableParseFinishedInterrupt(CHDataTypeEnum[] types) {
            this.types = types;
        }
    }

    private static class MergeBatchData {
        protected List<String> data;
        protected int cellCount;
    }

    private static boolean hasEmptyColumn(String line) {
        Matcher matcher = EMPTY_COLUMN_PATTERN.matcher(line);
        return matcher.find();
    }

    private static int fillNull(StringBuilder sbf, int start, String cellReference) {
        CellReference cellRef = new CellReference(cellReference);
        return fillNull(sbf, start, cellRef.getCol());
    }

    private static int fillNull(StringBuilder sbf, int start, int end) {
        for (; start < end; start++) {
            sbf.append(",null");
        }
        return start;
    }

    private static int fillEmpty(StringBuilder sbf, int start, String cellReference) {
        return fillEmpty(sbf, start, new CellReference(cellReference).getCol());
    }

    private static int fillEmpty(StringBuilder sbf, int start, int end) {
        for (; start < end; start++) {
            sbf.append(",");
        }
        return start;
    }

    private static String convertCellTimeValueToDateTime(String formattedValue, DateTimeFormatter formatter) {
        if (NUM_PATTERN.matcher(formattedValue).matches()) {
            double doubleValue = Double.valueOf(formattedValue);
            if (DateUtil.isValidExcelDate(doubleValue)) {
                LocalDateTime localDateTime = DateUtil.getLocalDateTime(doubleValue);
                formattedValue = localDateTime.format(formatter);
            }
        }
        return formattedValue;
    }

}
