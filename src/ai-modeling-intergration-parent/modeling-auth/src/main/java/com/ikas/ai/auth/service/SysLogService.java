package com.ikas.ai.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.auth.model.dto.SysLogPageDTO;
import com.ikas.ai.common.model.OperationLog;
import com.ikas.ai.common.model.base.PageQuery;
import org.apache.poi.ss.usermodel.Workbook;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface SysLogService extends IService<OperationLog> {
    List<OperationLog> selectPage(OperationLog operationLog);

    PageInfo<OperationLog> queryPage(SysLogPageDTO sysLogPageDTO, PageQuery pageQuery);

    Workbook export(SysLogPageDTO sysLogPageDTO, HttpServletResponse response);

    void clearExpireLog();
}
