package com.ikas.file.test;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * excel文件解析
 */
public class FileParseHandler {

    public static void main(String[] args) {
        String objectName = "12083ea5255f7f97e682e397016bd26c/ddd.doc";
        String md5 = objectName.substring(0, objectName.indexOf("/"));
        System.out.println(md5);
    }

    //配置文件目录
    private static final String CONFIG_DIR = "C:\\Users\\deng.baohui\\Desktop\\CSV导出文件\\循环水泵\\1号机组-B泵\\";

//    public static final String[] TIMESTAMP_ARRAY = new String[]{
//            "2024/06/28 22:35:00~2024/06/29 23:30:00",
//            "2024/07/02 11:45:00~2024/07/08 21:10:00",
//            "2024/07/11 11:10:00~2024/07/12 16:00:00"
//    };

    public static final String[] TIMESTAMP_ARRAY = new String[]{
            "2024/06/28 22:35:00~2024/06/29 23:30:00",
            "2024/07/02 11:45:00~2024/07/08 21:10:00",
            "2024/07/11 11:10:00~2024/07/12 16:00:00",
            "2024/07/19 10:00:00~2024/07/21 09:00:00"
    };

//    public static final String[] TIMESTAMP_ARRAY = new String[]{
//            "2024/07/14 15:20:00~2024/07/18 01:00:00",
//            "2024/06/02 10:30:00~2024/06/03 13:00:00",
//            "2024/06/06 14:30:00~2024/06/08 21:00:00",
//            "2024/07/07 19:50:00~2024/07/12 15:00:00",
//            "2024/06/20 05:00:00~2024/06/29 07:30:00"
//    };

//    public static final String[] TIMESTAMP_ARRAY = new String[]{
//            "2024/07/07 19:50:00~2024/07/12 15:00:00",
//            "2024/06/20 05:00:00~2024/06/29 07:30:00"
//    };


//    private static final String CONFIG_DIR = "C:\\Users\\deng.baohui\\Desktop\\CSV导出文件\\锅炉设备\\1号A泵\\";

//    private static final String CONFIG_DIR = "C:\\Users\\deng.baohui\\Desktop\\CSV导出文件\\锅炉设备\\1号B泵\\";

//    private static final String CONFIG_DIR = "C:\\Users\\deng.baohui\\Desktop\\CSV导出文件\\锅炉设备\\2号A泵\\";

//    private static final String CONFIG_DIR = "C:\\Users\\deng.baohui\\Desktop\\CSV导出文件\\锅炉设备\\2号B泵\\";


    //csv文件输出目录
    private static final String OUTPUT_DIR = "C:\\Users\\deng.baohui\\Desktop\\CSV导出文件\\输出结果\\";

    //读取目录文件数据
    public static List<JSONObject> excelReader(){
        List<JSONObject> list = Lists.newArrayList();
        File directory = new File(CONFIG_DIR);
        File[] files = directory.listFiles((dir, name) -> name.toLowerCase().endsWith(".xlsx") || name.toLowerCase().endsWith(".xls"));

        if (files != null && files.length > 0) {
            for (File file : files) {
                System.out.println(" ===========================开始解析文件:["+file.getName()+"]数据=======================");
                list.addAll(readExcelFile(file));
                System.out.println(" ===========================结束解析=======================");
            }
        }
        return list;
    }
    //读取excel文件中的源点数据
    private static List<JSONObject> readExcelFile(File file) {
        List<JSONObject> list = Lists.newArrayList();
        try (FileInputStream fileInputStream = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fileInputStream)) {
            // 获取第一个工作表
            Sheet sheet = workbook.getSheetAt(0);
            // 遍历行
            Row titleRow = sheet.getRow(0);
            Map<String, Integer> map = new LinkedHashMap<>();
            for (int i = 0; i < sheet.getLastRowNum(); i++) {
                Cell cellName = titleRow.getCell(i);
                if(cellName == null){
                    break;
                }
                if("参数别名".equals(cellName.getStringCellValue())){
                    map.put(cellName.getStringCellValue(), i);
                }
                if("参数类型".equals(cellName.getStringCellValue())){
                    map.put(cellName.getStringCellValue(), i);
                }
                if("设备层级激活".equals(cellName.getStringCellValue())){
                    map.put(cellName.getStringCellValue(), i);
                }
                if("源点".equals(cellName.getStringCellValue())){
                    map.put(cellName.getStringCellValue(), i);
                }
            }
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                JSONObject jsonObject = new JSONObject(true);
                Row row = sheet.getRow(i);
                Integer index1 = map.get("参数别名");
                Cell cell = row.getCell(index1);
                String name = cell.getStringCellValue();

                Integer index2 = map.get("参数类型");
                Cell cell2 = row.getCell(index2);
                String paramType = cell2.getStringCellValue();

                Integer index3 = map.get("设备层级激活");
                Cell cell3 = row.getCell(index3);
                String status = cell3.getStringCellValue();

                Integer index4 = map.get("源点");
                Cell cell4 = row.getCell(index4);
                String meteCode = CellType.NUMERIC.equals(cell4.getCellType()) ? cell4.getNumericCellValue() + "":cell4.getStringCellValue();

                System.out.println(" name=" + name +", paramType="+ paramType +", status="+ status + ", meteCode="+meteCode);
                if(("外部".equals(paramType) && "已激活".equals(status)) || ("1".equals(paramType) && "1".equals(status))){
                    jsonObject.put("name", name);
                    jsonObject.put("meteCode", meteCode);
                    list.add(jsonObject);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    //生成csv文件
    public static void generateCSV(String fileName, List<JSONObject> dataList) {
        //生成单个csv文件
        String[] titles = new String[]{"TM", "GN", "AV"};
        List<String> titleCols = Arrays.asList(titles);
        if(!CollUtil.isEmpty(dataList)){
            File directory = new File(OUTPUT_DIR);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            File file = new File(directory, fileName);
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
                String titleLine = titleCols.stream().collect(Collectors.joining(","));
                //writer.write("\uFEFF"); // 写入UTF-8 BOM
                writer.write(titleLine);
                writer.newLine();

                // 写入数据
                for (int i = 0; i < dataList.size(); i++) {
                    try {
                        JSONObject jsonObject = dataList.get(i);
                        List<Object> list = Lists.newArrayList();

                        list.add(jsonObject.getString("TM"));
                        list.add(jsonObject.getString("GN"));
                        list.add(jsonObject.getDouble("AV"));
                        writeRow(writer, list);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    //生成csv文件
    public static void generateBigCSV(String fileName, List<String> titleCols, List<List<Object>> dataList) {
        //生成单个csv文件
        if(!CollUtil.isEmpty(dataList)){
            File directory = new File(OUTPUT_DIR);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            File file = new File(directory, fileName);
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
                String titleLine = titleCols.stream().collect(Collectors.joining(","));
                writer.write(titleLine);
                writer.newLine();

                //写入数据
                dataList.stream().filter(objList -> objList.size() == titleCols.size()).forEach(data ->{
                    try {
                        writeRow(writer, data);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static void writeRow(BufferedWriter writer, List<Object> columns) throws IOException {
        for (int i = 0; i < columns.size(); i++) {
            String columnValue = columns.get(i) + "";
            // 将可能含有逗号、双引号或者换行符的字段用双引号包围，并转义内部的双引号
            if (columnValue.contains(",") || columnValue.contains("\"") || columnValue.contains("\n")) {
                columnValue = "\"" + columnValue.replace("\"", "\"\"") + "\"";
            }
            writer.write(columnValue);
            if (i < columns.size() - 1) {
                writer.write(",");
            }
        }
        writer.newLine();
    }

    public static void zipFile(){
        String sourceDirPath = OUTPUT_DIR;
        try (FileOutputStream fos = new FileOutputStream(sourceDirPath + "汇总后文件.zip" );
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            Path sourceDir = Paths.get(sourceDirPath);
            Files.walk(sourceDir)
                    .filter(path -> path.toString().endsWith(".csv"))
                    .forEach(path -> {
                        try {
                            Path relativePath = sourceDir.relativize(path);
                            ZipEntry zipEntry = new ZipEntry(relativePath.toString());
                            zos.putNextEntry(zipEntry);

                            if (Files.isRegularFile(path)) {
                                Files.copy(path, zos);
                            }
                            zos.closeEntry();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
