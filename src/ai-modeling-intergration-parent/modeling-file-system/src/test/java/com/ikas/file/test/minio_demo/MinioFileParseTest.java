package com.ikas.file.test.minio_demo;


import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.filesystem.minio.util.MinioFileParseUtil;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.io.*;
import java.net.URL;
import java.util.Iterator;
import java.util.List;

/**
 * minio文件解析demo
 * @author dbh
 */
@SpringBootConfiguration
@SpringBootTest
@RunWith(SpringRunner.class)
@ComponentScan(value = "com.ikas")
public class MinioFileParseTest {

    @Resource
    private MyMinioClient myMinioClient;
    @Resource
    private MinioFileParseUtil minioFileParseUtil;


    @Test
    public void test(){
        minioFileParseUtil.readCsvFile("ikas-files", "41ece459cb6d20a55aca8a15c61d9e7b/expanded_data_big.csv");
    }
    @Test
    public void test1(){
        minioFileParseUtil.readExcelFile("ikas-files", "测点数据模板（DCS.xlsx");
    }

    /**
     * 获取临时访问地址
     */
    @Test
    public void getURL(){
        String policyUrl = myMinioClient.getPolicyUrl("ikas-files", "1号A泵-汇总文件.csv");
        try (InputStream inputStream = new URL(policyUrl).openStream()) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
                for (CSVRecord csvRecord : csvParser) {
                    List<String> contents = csvRecord.toList();
                    for (int i = 0; i < contents.size(); i++) {
                        System.out.print(contents.get(i) + ",");
                    }
                    System.out.println();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * 解析csv文件内容
     * @throws Exception
     */
    @Test
    public void parseCsvFile() {
        InputStream inputStream = myMinioClient.getInputstream("ikas-files", "41ece459cb6d20a55aca8a15c61d9e7b/expanded_data_big.csv");
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
            for (CSVRecord csvRecord : csvParser) {
                List<String> contents = csvRecord.toList();
                for (int i = 0; i < contents.size(); i++) {
                    System.out.print(contents.get(i) + ",");
                }
                System.out.println();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 解析excel数据
     */
    @Test
    public void parseExcelFile() {
        InputStream inputStream = myMinioClient.getInputstream("ikas-files", "测点数据模板（DCS.xlsx");
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                Iterator<Cell> iterator = row.iterator();
                while (iterator.hasNext()){
                    Cell cell = iterator.next();
                    if (cell != null) {
                        Object cellValue = null;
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
                        System.out.print(cellValue + ",");
                    }
                }
                System.out.println();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
