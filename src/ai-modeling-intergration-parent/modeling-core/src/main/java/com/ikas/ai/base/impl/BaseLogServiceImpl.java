package com.ikas.ai.base.impl;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.base.BaseLogDao;
import com.ikas.ai.common.model.OperationLog;
import org.springframework.stereotype.Service;


@Service
public class BaseLogServiceImpl extends ServiceImpl<BaseLogDao, OperationLog> implements IService<OperationLog> {

    /**
     * 新增操作日志
     * @param operationLog
     */
    public void addLog(OperationLog operationLog) {
        this.save(operationLog);
    }
}
