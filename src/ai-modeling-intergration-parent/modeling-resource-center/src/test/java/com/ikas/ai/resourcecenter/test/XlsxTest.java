package com.ikas.ai.resourcecenter.test;

import cn.hutool.core.io.resource.ClassPathResource;
import com.ikas.ai.resourcecenter.module.datasource.util.DSUtil;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/19 15:43
 * @version: V1.0
 */
public class XlsxTest {

    public static void main(String[] args) {
        ClassPathResource resource = new ClassPathResource("Data2021-01-12.xlsx");
        try (InputStream inputStream = resource.getStream(); Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> iterator = sheet.iterator();
            while (iterator.hasNext()) {
                Row row = iterator.next();
                short lastCellNum = row.getLastCellNum();
                StringBuilder sbf = new StringBuilder();
                for (int i = 0; i < lastCellNum; i++) {
                    Cell cell = row.getCell(i);
                    sbf.append(DSUtil.getCellValue(cell)).append(", ");
                }
                System.out.println(sbf.substring(0, sbf.length() - 1));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

}
