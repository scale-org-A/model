package com.ikas.ai.resourcecenter.module.datasource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.datasource.model.po.Driver;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DriverRespVO;

import java.util.List;

/**
 * @author deng.baohui
 * @description 针对表【t_data_driver(驱动管理类)】的数据库操作Service
 * @createDate 2022-10-18 14:55:42
 */
public interface DriverService extends IService<Driver> {

    List<DriverRespVO> listDriver();
}
