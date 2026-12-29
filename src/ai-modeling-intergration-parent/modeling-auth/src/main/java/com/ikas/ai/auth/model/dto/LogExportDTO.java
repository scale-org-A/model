package com.ikas.ai.auth.model.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

@Data
public class LogExportDTO {

    // 指标编码
    @Excel(name = "用户名", width = 20, fixedIndex = 0)
    private String operationUsername;

    // 指标名称
    @Excel(name = "姓名", width = 20, fixedIndex = 1)
    private String operationName;

    // 计算公式
    @Excel(name = "操作人ip", width = 20, fixedIndex = 2)
    private String operationIp;

    @Excel(name = "操作时间", width = 25, fixedIndex = 3)
    private String createTime;

    @Excel(name = "功能模块", width = 10, fixedIndex = 4)
    private String title;

    @Excel(name = "功能点", width = 10, fixedIndex = 5)
    private String function;

    @Excel(name = "操作日志", width = 10, fixedIndex = 6)
    private String content;
}
