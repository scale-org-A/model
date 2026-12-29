package com.ikas.ai.resourcecenter.module.datasource.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.common.miniIO.config.MinioProperties;
import com.ikas.ai.common.model.base.KeyValue;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.*;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DirDataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.ColumnVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.STableTagInfoVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.TableInfoVO;
import com.ikas.ai.resourcecenter.module.datasource.util.DSUtil;
import io.minio.StatObjectResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

/**
 * @desc: 目录数据源 Handler
 * @author: wx
 * @date: 2023/9/12 17:10
 * @version: V1.0
 */
@Slf4j
@Component
@SuppressWarnings("all")
public class DirDataSourceHandler implements IDataSourceHandler {

    @Resource(name = "clickhouseDS")
    private DataSource clickhouseDS;

    @Resource
    private MinioProperties minioProperties;
    @Resource
    private MyMinioClient myMinioClient;

    @Resource
    private DBDataSourceHandler databaseHandler;

    @Override
    public List<List<Object>> list(DataSource dataSource, DataSourceDataQueryDTO dto) {
        DirDataSource config = JSONObject.parseObject(dataSource.getConfig(), DirDataSource.class);
        if (StrUtil.isNotBlank(config.getClusterTableName())) {
            dto.setTable(config.getClusterTableName());
            return databaseHandler.list(clickhouseDS, dto);
        }

        String mergeFile = dataSource.getId() + ".csv";
        String[] files = config.getFiles();
        if (Objects.equals(config.getMerge(), 1) && files[files.length - 1].equals(mergeFile)) {
            String filePath = config.getDirPath() + mergeFile;
            try (InputStream is = myMinioClient.getInputstream(config.getPathPrefix(), filePath)) {
                return DSUtil.listBigCSV(is, dto.getPage(), dto.getSize());
            } catch (IOException e) {
                throw new BusinessException("文件查询异常：文件下载失败：", e);
            }
        } else {
            throw new BusinessException("该目录数据源不支持查询操作");
        }
    }

    @Override
    public long count(DataSource dataSource, DataSourceDataQueryDTO dto) {
        DirDataSource config = JSONObject.parseObject(dataSource.getConfig(), DirDataSource.class);
        if (StrUtil.isNotBlank(config.getClusterTableName())) {
            dto.setTable(config.getClusterTableName());
            return databaseHandler.count(clickhouseDS, dto);
        }

        String mergeFile = dataSource.getId() + ".csv";
        String[] files = config.getFiles();
        if (Objects.equals(config.getMerge(), 1) && files[files.length - 1].equals(mergeFile)) {
            String filePath = config.getDirPath() + mergeFile;
            try (InputStream is = myMinioClient.getInputstream(config.getPathPrefix(), filePath); BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(is))) {
                return bufferedReader.lines().count();
            } catch (IOException e) {
                throw new BusinessException("目录数据源统计异常：下载文件异常：", e);
            }
        } else {
            throw new BusinessException("该目录数据源不支持统计操作");
        }
    }

    @Override
    public List<ColumnVO> title(DataSource dataSource, String tableName) {
        DirDataSource config = JSONObject.parseObject(dataSource.getConfig(), DirDataSource.class);
        if (StrUtil.isNotBlank(config.getClusterTableName())) {
            return databaseHandler.title(clickhouseDS, config.getClusterTableName());
        }
        return Collections.emptyList();
    }

    @Override
    public List<TableInfoVO> tables(DataSource dataSource, TableQueryDTO dto) {
        DirDataSource config = JSONObject.parseObject(dataSource.getConfig(), DirDataSource.class);
        if (StrUtil.isNotBlank(config.getClusterTableName())) {
            return databaseHandler.tables(clickhouseDS, dto);
        }
        return Collections.emptyList();
    }

    @Override
    public List<STableTagInfoVO> tableTags(DataSource dataSource, STableTagQueryDTO dto) {
        return Collections.emptyList();
    }

    @Override
    public DataSourceTypeEnum support() {
        return DataSourceTypeEnum.DIR;
    }

    /**
     * 合并文件
     * @param id
     * @param dto
     * @param types
     * @param dirPath
     * @param dirExt
     * @return
     */
    public JSONObject mergeCSVAndXLSX(long id, DirDataSourceAddOrUpdateDTO dto, List<String> types, String dirPath, String dirExt){
        JSONObject jsonObject = new JSONObject(true);
        List<DirDataSourceAddOrUpdateDTO.MinioObject> listObject = dto.getListObject();
        switch (dirExt.toLowerCase()){
            case "all":
                break;
            case "csv":
                listObject = listObject.stream().filter(item->item.getExt().equalsIgnoreCase("csv")).collect(Collectors.toList());
                break;
            case "xls":
            case "xlsx":
                throw new BusinessException("暂时不支持excel文件合并");
                //listObject = listObject.stream().filter(item->item.getExt().startsWith("xls")).collect(Collectors.toList());
                //break;
            default:
                throw new BusinessException("目录文件格式参数错误");
        }
        //获取文件夹总大小
        long fileSize = listObject.stream().mapToLong(item -> {
            try {
                StatObjectResponse response = myMinioClient.getObjectInfo(item.getBucket(), item.getObjectName());
                return response.size();
            } catch (Exception e) {
                return 0;
            }
        }).sum();
        File file = null;
        //大于100M
        if (fileSize >= 104857600) {
            file = mergeBigCSVAndXLSX(id, dto, types);
        } else {
            file = mergeSmallCSVAndXLSX(id, dto, types);
        }
        //上传到miniIO文件
        InputStream inputStream = null;
        try {
            inputStream = new FileInputStream(file);
            String bucket = minioProperties.getBucket();
            String objectName = id + "/" + file.getName();
            myMinioClient.uploadFile(bucket, objectName, inputStream);
            jsonObject.put("bucket", bucket);
            jsonObject.put("objectName", objectName);
            jsonObject.put("ext", FileUtil.extName(file.getName()));
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            throw new BusinessException("系统异常, " + e.getMessage());
        } finally {
            if(file != null){
                file.delete();
            }
        }
        return jsonObject;
    }

    //合并大文件
    public File mergeBigCSVAndXLSX(long id, DirDataSourceAddOrUpdateDTO dto, List<String> types) {
        List<DirDataSourceAddOrUpdateDTO.MinioObject> listObject = dto.getListObject();
        InputStream[] ins = new InputStream[listObject.size()];
        String[] titleArr = new String[listObject.size() + 1];
        titleArr[0] = "DATETIME";
        try {
            for (int i = 0; i < listObject.size(); i++) {
                DirDataSourceAddOrUpdateDTO.MinioObject minioObject = listObject.get(i);
                InputStream inputstream = myMinioClient.getInputstream(minioObject.getBucket(), minioObject.getObjectName());
                ins[i] = inputstream;
                String objectName = minioObject.getObjectName();
                titleArr[i + 1] = FileUtil.mainName(objectName.substring(objectName.lastIndexOf("/") + 1));
            }
            File mergedFile = File.createTempFile("tempMergeFile_" + id, ".csv");
            String[] array = types.stream().toArray(String[]::new);
            if (Objects.equals(dto.getMergeType(), 2)) {
                DSUtil.mergeBigXlsxOrCsv(ins, array, mergedFile, titleArr);
            } else {
                DSUtil.mergeBigXlsxOrCsv(ins, array, mergedFile, null);
            }
            return mergedFile;
        } catch (IOException e) {
            throw new RuntimeException("新增Dir数据源：合并文件异常", e);
        } finally {
            for (InputStream is : ins) {
                try {
                    if (is != null) is.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public boolean isDouble(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    //合并小文件
    public File mergeSmallCSVAndXLSX(long id, DirDataSourceAddOrUpdateDTO dto, List<String> types) {
        List<BufferedReader> bufferedReaders = new ArrayList<>();
        List<InputStream> inputStreams = new ArrayList<>();
        List<Workbook> workbooks = new ArrayList<>();

        try {
            List<DirDataSourceAddOrUpdateDTO.MinioObject> listObject = dto.getListObject();
            ConcurrentSkipListMap<String,List<KeyValue>> map = new ConcurrentSkipListMap<>();
            //定义标题数组
            List<String> titleList = new ArrayList<>(listObject.size() + 1);
            titleList.add(0, "DATETIME");
            for (int i = 0; i < listObject.size(); i++) {
                DirDataSourceAddOrUpdateDTO.MinioObject minioObject = listObject.get(i);
                InputStream inputstream = myMinioClient.getInputstream(minioObject.getBucket(), minioObject.getObjectName());
                String objectName = minioObject.getObjectName();
                String title = FileUtil.mainName(objectName.substring(objectName.lastIndexOf("/") + 1));
                titleList.add(title);
                // 获取标题行
                switch (types.get(i)){
                    case "csv":
                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputstream, "UTF-8"));
                        if (bufferedReader == null) {
                            throw new IllegalStateException("Failed to create BufferedReader");
                        }
                        bufferedReaders.add(bufferedReader);

                        try (BufferedReader reader = bufferedReader) {
                            List<String> iterator = reader.lines().collect(Collectors.toList());
                            //移除标题
                            iterator.remove(0);
                            iterator.parallelStream().filter(Objects::nonNull).forEach(item ->{
                                if(item.contains(",")) {
                                    String[] split = item.split(",");
                                    //设定第一列为时间列，后期根据实际需求进行调整
                                    if(split.length == 2){
                                        String dateTime = split[0];
                                        String value = split[1];
                                        map.computeIfAbsent(dateTime, k -> new ArrayList<>()).add(new KeyValue<>(title, value));
                                    }
                                    if(split.length == 3){
                                        String dateTime = split[0];
                                        String value = split[2];
                                        map.computeIfAbsent(dateTime, k -> new ArrayList<>()).add(new KeyValue<>(title, value));
                                    }
                                }
                            });
                        }
                        break;
                    case "xls":
                    case "xlsx":
                        /*Workbook workbook = WorkbookFactory.create(inputstream);
                        inputStreams.add(inputstream);
                        workbooks.add(workbook);
                        Sheet sheet = workbook.getSheetAt(0);
                        map.putIfAbsent(title, new ArrayList<>()).add(sheet.rowIterator());*/
                        break;
                    default:
                        throw new BusinessException("参数不合法");
                }
            }
            File mergedFile = File.createTempFile("temp_merge_file_" + id, ".csv");
            log.info("新增Dir数据源, 临时合并文件本地地址：{}", mergedFile.getAbsolutePath());
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(mergedFile))) {
                if (Objects.equals(dto.getMergeType(), 2)) {
                    // 写标题行
                    writer.write(titleList.stream().collect(Collectors.joining(",")));
                    writer.write("\r\n");

                    // 写数据行
                    for(Map.Entry<String,List<KeyValue>> entry : map.entrySet()){
                        List<String> list = new ArrayList<>();
                        String entryKey = entry.getKey();
                        list.add(entryKey);
                        List<KeyValue> values = entry.getValue();
                        //从1开始， 0列是时间字段
                        for (int i = 1; i < titleList.size(); i++) {
                            String key = titleList.get(i);
                            Object obj = values.stream().filter(item -> key.equals(item.getKey())).map(KeyValue::getValue).findFirst().orElse(null);
                            list.add(obj + "");
                        }
                        writer.write(list.stream().collect(Collectors.joining(",")));
                        writer.write("\r\n");
                    }
                } else {
                    //待后续需求明确再完善TODO
                    // 写标题行
                    /*Set<Integer> repeats = new HashSet<>();
                    List<String> titles = new ArrayList<>();
                    int[] initIdx = new int[iterators.length];
                    boolean hasRemainingLines = readTitleCells(iterators, initIdx, titles, repeats);
                    if (hasRemainingLines) {
                        String[] cells = titles.toArray(new String[0]);
                        String line = getMergeFileLine(cells, repeats, dto.getDistinct());
                        writer.write(line);
                        writer.write("\r\n");

                        // 写数据行
                        while (hasRemainingLines) {
                            Arrays.fill(cells, "");
                            hasRemainingLines = readDataCells(iterators, initIdx, cells);
                            if (hasRemainingLines) {
                                line = getMergeFileLine(cells, repeats, dto.getDistinct());
                                writer.write(line);
                                writer.write("\r\n");
                            }
                        }
                    }*/
                }
            }
            return mergedFile;
        } catch (IOException e) {
            throw new RuntimeException("新增Dir数据源：合并文件异常", e);
        } finally {
            for (BufferedReader reader : bufferedReaders) {
                try {
                    reader.close();
                } catch (IOException e) {
                    log.error("新增Dir数据源：关闭reader异常", e);
                }
            }
            for (Workbook workbook : workbooks) {
                try {
                    workbook.close();
                } catch (IOException e) {
                    log.error("新增Dir数据源：关闭workbook异常", e);
                }
            }
            for (InputStream inputStream : inputStreams) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    log.error("新增Dir数据源：关闭inputStream异常", e);
                }
            }
        }
    }

    public String getMergeFileLine(String[] cells, Set<Integer> repeatIdx, Integer distinct) {
        if (Objects.equals(distinct, 1) && CollUtil.isNotEmpty(repeatIdx)) {
            String[] lineItems = new String[cells.length - repeatIdx.size()];
            for (int i = 0, j = 0; i < cells.length; i++) {
                if (repeatIdx.contains(i)) {
                    continue;
                }
                lineItems[j++] = cells[i];
            }
            return ArrayUtil.join(lineItems, ",");
        } else {
            return ArrayUtil.join(cells, ",");
        }
    }

    public boolean writeCell(String[] cells, Iterator iterator, int iteratorIndex) {
        String ts = "";
        String val = "";
        boolean hasRemainingLines = iterator.hasNext();
        if (hasRemainingLines) {
            Object next = iterator.next();
            if (next != null) {
                if (next instanceof String) {
                    String line = (String) next;
                    String[] split = line.split(",");
                    ts = split[0];
                    val = split.length > 1 ? split[1] : val;
                } else if (next instanceof Row) {
                    Row row = (Row) next;
                    Cell tsCell = row.getCell(0);
                    if (tsCell != null) {
                        ts = DSUtil.getCellValue(tsCell);
                    }
                    Cell valCell = row.getCell(1);
                    if (valCell != null) {
                        val = DSUtil.getCellValue(valCell);
                    }
                }
            }
        }
        String firstCell = cells[0];
        if (StrUtil.isBlank(firstCell) && StrUtil.isNotBlank(ts)) {
            cells[0] = ts;
        }
        cells[iteratorIndex + 1] = val;
        return hasRemainingLines;
    }

    public boolean readTitleCells(Iterator[] iterators, int[] initIdx, List<String> cells, Set<Integer> repeats) {
        return readLineCells(iterators, initIdx, null, 0, (idx, cell) -> {
            if (cells.contains(cell)) {
                repeats.add(idx);
            }
            cells.add(cell);
        });
    }

    public boolean readDataCells(Iterator[] iterators, int[] readIdx, String[] cells) {
        return readLineCells(iterators, null, readIdx, cells.length, (idx, cell) -> cells[idx] = cell);
    }

    public boolean readLineCells(Iterator[] iterators, int[] initIdx, int[] readIdx, int size, BiConsumer<Integer, String> consumer) {
        int startIdx = 0;
        int endIdx = 0;
        boolean hasRemainingLines = false;
        for (int i = 0; i < iterators.length; i++) {
            Iterator iterator = iterators[i];
            if (initIdx != null) initIdx[i] = startIdx;
            if (readIdx != null) {
                startIdx = readIdx[i];
                endIdx = i + 1 == iterators.length ? size : readIdx[i + 1];
            }
            if (iterator.hasNext()) {
                hasRemainingLines = true;
                Object next = iterator.next();
                if (next instanceof String) {
                    String line = (String) next;
                    String[] split = line.split(",", -1);
                    for (String cell : split) {
                        if (endIdx > 0 && startIdx >= endIdx) {
                            break;
                        }
                        consumer.accept(startIdx++, cell);
                    }
                } else if (next instanceof Row) {
                    Row row = (Row) next;
                    for (Cell cell : row) {
                        if (endIdx > 0 && startIdx >= endIdx) {
                            break;
                        }
                        String cellValue = DSUtil.getCellValue(cell);
                        consumer.accept(startIdx++, cellValue);
                    }
                }
            }
        }
        return hasRemainingLines;
    }
}
