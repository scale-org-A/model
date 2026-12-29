package com.ikas.ai.filesystem.minio.util;

import com.google.common.collect.Lists;
import com.ikas.ai.common.miniIO.MyMinioClient;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@SuppressWarnings("all")
public class MinioFileParseUtil {

    @Resource
    private MyMinioClient myMinioClient;


    private Map<String,List<Object>> buildMap(CSVRecord titileRecord, List<CSVRecord> records){
        Map<String,List<Object>> map = new ConcurrentHashMap<>();
        records.parallelStream().forEach(csvRecord -> {
            List<String> titles = titileRecord.toList();
            List<String> contents = csvRecord.toList();
            for (int i = 0; i < titles.size(); i++) {
                String key = titles.get(i);
                String value = contents.get(i);
                map.computeIfAbsent(key, v -> new ArrayList<>()).add(value);
            }
        });
        return map;
    }

    /**
     *  读取minio远程文件内容
     * @param bucket
     * @param objectName 非文件名称，而是文件在bucket全路径
     */
    public Map<String,List<Object>> readCsvFile(String bucket, String objectName){
        Map<String,List<Object>> map;
        InputStream inputStream = myMinioClient.getInputstream(bucket, objectName);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
            List<CSVRecord> records = csvParser.getRecords();
            CSVRecord titileRecord = records.get(0);
            records.remove(0);
            map = buildMap(titileRecord, records);
        } catch (IOException e) {
            throw new RuntimeException("读取csv文件异常, " + e.getMessage());
        } finally {
            if(inputStream != null){
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return map;
    }

    /**
     * 根据文件远程路径读取数据
     * @param fileUrl
     */
    public Map<String,List<Object>> readCsvFile(String fileUrl){
        Map<String,List<Object>> map = null;
        try (InputStream inputStream = new URL(fileUrl).openStream()){
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
                List<CSVRecord> records = csvParser.getRecords();
                CSVRecord titileRecord = records.get(0);
                records.remove(0);
                map = buildMap(titileRecord, records);
            }
        } catch (Exception ex){
            throw new RuntimeException("读取csv文件异常, " + ex.getMessage());
        }
        return map;
    }

    /**
     *  读取minio远程文件内容
     * @param bucket
     * @param objectName 非文件名称，而是文件在bucket全路径
     */
    public Map<String,List<Object>> readExcelFile(String bucket, String objectName) {
        long start = System.currentTimeMillis();
        Map<String,List<Object>> map = new ConcurrentHashMap<>();
        InputStream inputStream = myMinioClient.getInputstream(bucket, objectName);
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            Row titleRow = sheet.getRow(0);
            Iterator<Cell> cellIterator = titleRow.iterator();
            List<String> titles = Lists.newArrayList();
            while(cellIterator.hasNext()){
                titles.add(cellIterator.next().getStringCellValue());
            }
            sheet.removeRow(titleRow);
            for (Row row : sheet) {
                for (int i = 0; i < titles.size(); i++) {
                    String key = titles.get(i);
                    Cell cell = row.getCell(i);
                    Object cellValue = null;
                    if (cell != null) {
                        CellType cellType = cell.getCellType();
                        switch (cellType){
                            case NUMERIC :
                                cellValue = cell.getNumericCellValue();
                                break;
                            case STRING:
                                cellValue = cell.getStringCellValue();
                                break;
                            case BOOLEAN:
                                cellValue = cell.getBooleanCellValue();
                                break;
                            case BLANK:
                                cellValue = "";
                                break;
                            case FORMULA:
                                cellValue =  cell.getCellFormula();
                                break;
                            case ERROR:
                                cellValue = cell.getErrorCellValue();
                                break;
                            case _NONE:
                                cellValue = null;
                                break;
                        }
                    } else {
                        cellValue = null;
                    }
                    map.computeIfAbsent(key, v -> new ArrayList<>()).add(cellValue);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("执行时间=" + (System.currentTimeMillis() - start)/1000 + "s");
        return map;
    }
}
