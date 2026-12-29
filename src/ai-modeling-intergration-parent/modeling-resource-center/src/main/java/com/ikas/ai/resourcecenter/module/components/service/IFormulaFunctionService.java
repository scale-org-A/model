package com.ikas.ai.resourcecenter.module.components.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.components.model.po.FormulaFunction;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @author: wang.qining
 * @date: 2023/10/16 15:19
 */
public interface IFormulaFunctionService extends IService<FormulaFunction> {
    List<String> getTypeList();

    Map<String, Object> getList();

    void add(String json);
}
