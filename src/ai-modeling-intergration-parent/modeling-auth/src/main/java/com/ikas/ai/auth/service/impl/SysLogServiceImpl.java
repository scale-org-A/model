package com.ikas.ai.auth.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.auth.dao.OperationLogDao;
import com.ikas.ai.auth.model.dto.LogExportDTO;
import com.ikas.ai.auth.model.dto.SysLogPageDTO;
import com.ikas.ai.auth.service.SysLogService;
import com.ikas.ai.common.model.OperationLog;
import com.ikas.ai.common.model.base.PageQuery;
import com.ikas.ai.common.utils.*;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysLogServiceImpl extends ServiceImpl<OperationLogDao, OperationLog> implements SysLogService {

    @Autowired
    private OperationLogDao operationLogDao;

    @Override
    public List<OperationLog> selectPage(OperationLog operationLog) {
        LambdaQueryWrapper<OperationLog> queryWrapper = new LambdaQueryWrapper<OperationLog>()
                .eq(operationLog.getStatus() != null, OperationLog::getStatus, operationLog.getStatus())
                .eq(StringUtil.isNotBlank(operationLog.getLogType()), OperationLog::getLogType, operationLog.getLogType())
                .orderByDesc(OperationLog::getCreateTime);
        List<OperationLog> list = list(queryWrapper);
        return list;
    }

    @Override
    public PageInfo<OperationLog> queryPage(SysLogPageDTO sysLogPageDTO, PageQuery pageQuery) {
        PageUtil.configPageHelperWithSortType(pageQuery.getPage(),pageQuery.getSize(),"create_time",sysLogPageDTO.getSortType());
        LambdaQueryWrapper<OperationLog> queryWrapper = new LambdaQueryWrapper<OperationLog>()
                .like(StringUtil.isNotBlank(sysLogPageDTO.getOperationUsername()), OperationLog::getOperationUsername, sysLogPageDTO.getOperationUsername())
                .like(StringUtil.isNotBlank(sysLogPageDTO.getOperationName()), OperationLog::getOperationName, sysLogPageDTO.getOperationName())
                .like(StringUtil.isNotBlank(sysLogPageDTO.getTitle()), OperationLog::getTitle, sysLogPageDTO.getTitle())
                .like(StringUtil.isNotBlank(sysLogPageDTO.getFunction()), OperationLog::getFunction, sysLogPageDTO.getFunction())
                .ge(StringUtil.isNotBlank(sysLogPageDTO.getStartTime()), OperationLog::getCreateTime, sysLogPageDTO.getStartTime())
                .le(StringUtil.isNotBlank(sysLogPageDTO.getEndTime()), OperationLog::getCreateTime, sysLogPageDTO.getEndTime());
        return new PageInfo<>(list(queryWrapper));
    }

    @Override
    public Workbook export(SysLogPageDTO sysLogPageDTO, HttpServletResponse response) {
        LambdaQueryWrapper<OperationLog> queryWrapper = new LambdaQueryWrapper<OperationLog>()
                .like(StringUtil.isNotBlank(sysLogPageDTO.getOperationUsername()), OperationLog::getOperationUsername, sysLogPageDTO.getOperationUsername())
                .like(StringUtil.isNotBlank(sysLogPageDTO.getOperationName()), OperationLog::getOperationName, sysLogPageDTO.getOperationName())
                .like(StringUtil.isNotBlank(sysLogPageDTO.getTitle()), OperationLog::getTitle, sysLogPageDTO.getTitle())
                .like(StringUtil.isNotBlank(sysLogPageDTO.getFunction()), OperationLog::getFunction, sysLogPageDTO.getFunction())
                .ge(StringUtil.isNotBlank(sysLogPageDTO.getStartTime()), OperationLog::getCreateTime, sysLogPageDTO.getStartTime())
                .ge(StringUtil.isNotBlank(sysLogPageDTO.getEndTime()), OperationLog::getCreateTime, sysLogPageDTO.getEndTime());
        List<OperationLog> list = list(queryWrapper);
        List<LogExportDTO> logExportDTOList = list.stream().map(i -> {
            LogExportDTO logExportDTO = BeanUtils.convert(i, LogExportDTO.class);
            logExportDTO.setCreateTime(DateUtil.format(i.getCreateTime(), DateTimeUtil.DATETIMEFORMATTPL));
            return logExportDTO;
        }).collect(Collectors.toList());
        // Export
        ExportParams exportParams = new ExportParams();
        exportParams.setSheetName("操作日志");
        return ExcelExportUtil.exportExcel(exportParams, LogExportDTO.class, logExportDTOList);
    }

    @Override
    public void clearExpireLog() {
        //删除半年前的日志
        Date halfYearAgo = DateUtil.offsetMonth(new Date(), -6);
        QueryWrapper<OperationLog> queryWrapper = new QueryWrapper<>();
        queryWrapper.lt("create_time", halfYearAgo);
        operationLogDao.delete(queryWrapper);
    }
}