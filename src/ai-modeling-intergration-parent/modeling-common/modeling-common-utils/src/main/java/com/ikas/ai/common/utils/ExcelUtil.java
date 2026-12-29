package com.ikas.ai.common.utils;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

import static org.apache.poi.ss.usermodel.CellType.BLANK;

/**
 * @author HXH
 * @ClassName: ExcelUtil
 * @Description: Excel工具类 2007或以上版本excel
 * @date 2021年7月17日
 */
@Slf4j
public class ExcelUtil {


    /**
     * @param @param  sheet 工作簿页表格对象
     * @param @param  startRowIndex 起始行下标
     * @param @return 参数
     * @return Map<Integer, Map < String, String>>  解析结果二维map集合
     * @throws
     * @Title: parseSheetData
     * @Description: 解析ExcelSheet数据
     * @author HXH
     */
    public static Map<Integer, Map<String, String>> parseSheet(Sheet sheet, int startRowIndex) {
        // 二维map集合
        Map<Integer, Map<String, String>> resultMap = new HashMap<>();
        try {
            // 获取行表头
            Row rowHead = sheet.getRow(startRowIndex);
            Map<Integer, String> rowHeadMap = parseSheetHeader(rowHead);

            // 列集合
            Map<String, String> rowDataMap;

            Row row = null;
            Cell cell = null;
            for (int i = startRowIndex + 1; i < sheet.getPhysicalNumberOfRows(); i++) {
                rowDataMap = new HashMap<>();
                row = sheet.getRow(i);
                for (int j = 0; j < rowHead.getLastCellNum(); j++) {
                    cell = row.getCell(j);
                    rowDataMap.put(rowHeadMap.get(j), getRightTypeCell(cell));
                }
                resultMap.put(i, rowDataMap);
            }
        } catch (Exception e) {
            log.error(String.format("ExcelXSSFUtil parseExcelSheet %s throw exception: %s", sheet.getSheetName(), e.getMessage()), e);
        }

        return resultMap;
    }

    /**
     * @param @param  row
     * @param @return 参数
     * @return Map<Integer, String>    返回类型
     * @throws
     * @Title: parseSheetHeader
     * @Description: 解析excel表行数据
     * @author HXH
     */
    public static Map<Integer, String> parseSheetHeader(Row row) {
        // 列集合
        Map<Integer, String> rowMap = new HashMap<Integer, String>();

        try {
            Cell cell = null;
            for (int j = 0; j < row.getLastCellNum(); j++) {
                cell = row.getCell(j);
                rowMap.put(j, getRightTypeCell(cell));
            }
        } catch (Exception e) {
            log.error(String.format("ExcelXSSFUtil parseSheetHeader throw exception: %s", e.getMessage()), e);
        }
        return rowMap;
    }

    /**
     * @param @param  cell
     * @param @param  rowNum
     * @param @param  lineNum
     * @param @return
     * @param @throws Exception    参数
     * @return String    返回类型
     * @throws
     * @Title: getRightTypeCell
     * @Description: 获取单元格相应的类型的值
     * @author HXH
     */
    public static String getRightTypeCell(Cell cell) throws Exception {
        // 单元格内容
        String result = "";
        // 如果单元格为空或者单元格里面的数据为空则返回
        if ((cell == null) || cell.equals(null) || (BLANK == cell.getCellType())) {
            result = "";
        } else {
            // 判断数据类型
            switch (cell.getCellType()) {
                case BLANK:
                    result = cell.getStringCellValue();
                    break;
                case BOOLEAN:
                    result = String.valueOf(cell.getBooleanCellValue());
                    break;
                case ERROR:
                    result = String.valueOf(cell.getErrorCellValue());
                    break;
                case FORMULA:
                    result = cell.getCellFormula();
                    break;
                case NUMERIC:
                    result = String.valueOf(cell.getNumericCellValue());
                    break;
                case STRING:
                    result = cell.getRichStringCellValue().getString();
                    break;
                default:
                    result = cell.getStringCellValue();
                    break;
            }
        }
        return result;
    }

    public static boolean isExcel2003(String fileName) {
        boolean isExcel2003 = true;
        if (fileName.matches("^.+\\.(?i)(xlsx)$") || fileName.matches("^.+\\.(?i)(xlsm)$")) {
            isExcel2003 = false;
        }
        return isExcel2003;
    }

    public static Workbook getWorkbook(boolean isExcel2003, InputStream inputStream) throws IOException {
        Workbook wb;
        if (isExcel2003) {
            wb = new HSSFWorkbook(inputStream);
        } else {
            wb = new XSSFWorkbook(inputStream);
        }
        return wb;
    }

    public static void closeResource(Closeable resource) {
        try {
            if (resource != null) {
                resource.close();
            }
        } catch (Exception e) {
            log.error(String.format("ExcelXSSFUtil closeStream throw exception: %s", e.getMessage()), e);
        }
    }

    /**
     * 导出到Excel文件
     * @param sheetName
     * @param colNameArray
     * @param colWidthArray
     * @param title
     * @param content
     * @param list
     * @return
     */
    public static Workbook writeSheet(String sheetName, String[] colNameArray, int[] colWidthArray, String title, String content, List<List<String>> list) {
        SXSSFWorkbook wb = new SXSSFWorkbook();
        // 创建单元格style
        XSSFCellStyle style = getStyle(wb);
        // 第二步，在webbook中添加一个sheet,对应Excel文件中的sheet
        Sheet sheet = wb.createSheet(sheetName);
        sheet.setDefaultColumnWidth(20 * 256);
        // 行坐标
        int nRowIndex = 0;
        if (StringUtils.isNotBlank(title)) {
            createHeaderRow(sheet, nRowIndex++, title, true, colNameArray.length - 1);
        }
        if (StringUtils.isNotBlank(content)) {
            createHeaderRow(sheet, nRowIndex++, content, false, colNameArray.length - 1);
        }
        // 第三步，在sheet中添加表头第0行,注意老版本poi对Excel的行数列数有限制short
        Row onrow = sheet.createRow(nRowIndex++);
        onrow.setHeight((short) (30 * 20));
        // 第四步，创建表头并设置值表头
        XSSFCellStyle styleHead = (XSSFCellStyle) style.clone();
        styleHead.setFillForegroundColor(IndexedColors.WHITE.getIndex());
        styleHead.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        XSSFFont font = (XSSFFont) wb.createFont();
        font.setColor(IndexedColors.BLACK.getIndex());
        XSSFCellStyle leftStyle = (XSSFCellStyle) style.clone();
        // 设置水平左对齐
        leftStyle.setAlignment(HorizontalAlignment.LEFT);
        for (int i = 0; i < colNameArray.length; i++) {
            Cell cell = onrow.createCell(i);
            cell.setCellValue(colNameArray[i]);
            cell.setCellStyle(styleHead);
        }
        // 冻结首行
        sheet.createFreezePane(0, nRowIndex, 0, nRowIndex);
        // 设置自动筛选
        CellRangeAddress cellRange = new CellRangeAddress(nRowIndex - 1, nRowIndex - 1, 0, colNameArray.length - 1);
        sheet.setAutoFilter(cellRange);
        // 第五步，创建单元格，并填写内容
        int nColIndex = 0;
        for (List<String> objs : list) {
            onrow = sheet.createRow(nRowIndex++);
            nColIndex = 0;
            // 序号
            Cell cell = onrow.createCell(nColIndex++);
            cell.setCellValue((int) (nRowIndex - 3));
            cell.setCellStyle(style);

            for (String obj : objs) {
                cell = onrow.createCell(nColIndex++);
                cell.setCellValue(obj);
                cell.setCellStyle(style);
            }
        }
        // 列宽度根据文字内容自适应，需要在单元格内容填上以后进行设置才能生效
        for (int i = 0; i < colWidthArray.length; i++) {
            sheet.setColumnWidth(i, colWidthArray[i]);
        }
        return wb;
    }

    private static void createHeaderRow(Sheet sheet, int rowIndex, String content, boolean bold, int lastCol) {
        SXSSFWorkbook wb = (SXSSFWorkbook) sheet.getWorkbook();
        Row firstRow = sheet.createRow(rowIndex);
        firstRow.setHeight((short) (600));
        CellRangeAddress cra = new CellRangeAddress(rowIndex, rowIndex, 0, lastCol);
        sheet.addMergedRegion(cra);
        Cell cell = firstRow.createCell(0);
        XSSFFont font = (XSSFFont) wb.createFont();
        font.setBold(bold);
        XSSFCellStyle style = getStyle(wb, false);
        style.setFont(font);
        cell.setCellValue(content);
        cell.setCellStyle(style);
    }

    private static XSSFCellStyle getStyle(SXSSFWorkbook wb) {
        return getStyle(wb, true);
    }

    private static XSSFCellStyle getStyle(SXSSFWorkbook wb, boolean hasBorder) {
        XSSFCellStyle style = (XSSFCellStyle) wb.createCellStyle();
        style.setWrapText(true);
        // 设置水平居中格式
        style.setAlignment(HorizontalAlignment.CENTER);
        // 设置水平垂直格式
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        BorderStyle border = hasBorder ? BorderStyle.THIN : BorderStyle.NONE;
        // 下边框
        style.setBorderBottom(border);
        // 左边框
        style.setBorderLeft(border);
        // 上边框
        style.setBorderTop(border);
        // 右边框
        style.setBorderRight(border);
        return style;
    }

    /**
     * 读取出filePath中的所有数据信息
     * 行读取
     * @param fis
     * @param is2003
     * @param sheetAt
     * @param filePath 如果文件流为空，则启用备用文件路径
     */
   public static List<JSONObject> getDataFromExcel(InputStream fis,boolean is2003,int sheetAt,String filePath) {
        List<JSONObject> list = new LinkedList<>();
        Workbook wookbook = null;
        try {
            if(fis == null){
                //兼容linux环境部署
                fis  = new FileInputStream(new File(filePath));
            }
            if(is2003){
                //2003版本的excel，用.xls结尾
                wookbook = new HSSFWorkbook(fis);
            }else{
                //2007版本的excel，用.xlsx结尾
                wookbook = new XSSFWorkbook(fis);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        //得到一个工作表
        Sheet sheet = wookbook.getSheetAt(sheetAt);
        //获得表头
        Row rowHead = sheet.getRow(0);
        //判断表头是否正确
        if(rowHead.getPhysicalNumberOfCells() != 14) {
            throw new RuntimeException("表头数据不对");
        }
        //获得数据的总行数
        int totalRowNum = sheet.getLastRowNum();
        //要获得属性
        String name = "";
        String latitude = "";
        //获得所有数据
        for(int i = 1 ; i <= totalRowNum ; i++) {
            JSONObject jsonObject = new JSONObject();
            //获得第i行对象
            Row row = sheet.getRow(i);
            int number = row.getPhysicalNumberOfCells();
            Iterator<Cell> iterator = rowHead.iterator();
            while (iterator.hasNext()){
                for (int n=0;n<number;n++){
                    String key = iterator.next().toString();
                    String value = "";
                    if(key.indexOf("监测时间")!=-1){
                        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        Date date = row.getCell((short)n).getDateCellValue();
                        if(date!=null){
                            value = dateFormat.format(date);
                        }
                    }else{
                        value = String.valueOf(row.getCell((short)n));
                    }
                    jsonObject.put(key,value);
                }
            }
            list.add(jsonObject);
        }
        return list;
    }

}
