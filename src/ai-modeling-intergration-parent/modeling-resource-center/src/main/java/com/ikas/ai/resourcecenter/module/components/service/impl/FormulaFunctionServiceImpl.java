package com.ikas.ai.resourcecenter.module.components.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.model.OperationLog;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.resourcecenter.module.components.dao.FormulaFunctionMapper;
import com.ikas.ai.resourcecenter.module.components.model.po.FormulaFunction;
import com.ikas.ai.resourcecenter.module.components.service.IFormulaFunctionService;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: wang.qining
 * @date: 2023/10/16 15:25
 */
@Service
public class FormulaFunctionServiceImpl extends ServiceImpl<FormulaFunctionMapper, FormulaFunction> implements IFormulaFunctionService {

    @Autowired
    private FormulaFunctionMapper mapper;

    @Override
    public List<String> getTypeList() {
        return mapper.getTypeList();
    }

    @Override
    public Map<String, Object> getList() {
        List<String> typeList = mapper.getTypeList();
        LambdaQueryWrapper<FormulaFunction> wrapper = new LambdaQueryWrapper<FormulaFunction>()
                .eq(FormulaFunction::getUseState, 1);
        List<FormulaFunction> list = this.list(wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("typeList", typeList);
        result.put("functionList", list);
        return result;
    }

    @Override
    public void add(String json) {
        JSONArray jsonArray = JSONArray.parseArray(json);
        List<FormulaFunction> list = new ArrayList<>();
        jsonArray.forEach(item -> {
            JSONObject o = (JSONObject) item;
            FormulaFunction function = new FormulaFunction();
            function.setFunctionName(o.getString("name"));
            function.setFunctionType(o.getString("ftype"));
            function.setReturnType(o.getString("rtype"));
            function.setParameter(o.getString("parameter"));
            function.setDescription(o.getString("description"));
            function.setUseState(1);
            list.add(function);
        });
        this.saveBatch(list);
    }
}
