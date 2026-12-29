package com.ikas.ai.server.module.flow.controller;

import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.flow.service.fix.FixFormulaCalculateComponentService;
import com.ikas.ai.server.module.flow.service.fix.FixFormulaCalculateMutilComponentService;
import com.ikas.ai.server.module.flow.service.fix.FixTimeSeriesComponentService;
import com.ikas.ai.server.module.flow.service.fix.StatusChangeRecognizeComponentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @ClassName: FixComponent
 * @description: 修复算法和其他数据相关接口
 * @author: qi.yilai
 * @create: 2025-02-26 10:28
 */
@RestController
@RequestMapping("/fix")
@Slf4j
public class FixComponentController {

    @Resource
    private FixTimeSeriesComponentService fixTimeSeriesComponentService;

    @Resource
    private StatusChangeRecognizeComponentService statusChangeRecognizeComponentService;

    @Resource
    private FixFormulaCalculateComponentService fixFormulaCalculateComponentService;

    @Resource
    private FixFormulaCalculateMutilComponentService fixFormulaCalculateMutilComponentService;

    /**
     * 修复算法
     *
     * @return
     */
    @RequestMapping("/fixComponent/{serviceName}")
    public JsonResult fixComponent(@PathVariable("serviceName") String serviceName) {
        if (serviceName.equals("fixTimeSeriesComponentService")) {
            fixTimeSeriesComponentService.updateFlow();
        } else if (serviceName.equals("statusChangeRecognizeComponentService")) {
            statusChangeRecognizeComponentService.updateFlow();
        } else if (serviceName.equals("fixFormulaCalculateComponentService")) {
            fixFormulaCalculateComponentService.updateFlow();
        } else if (serviceName.equals("fixFormulaCalculateMutilComponentService")) {
            fixFormulaCalculateMutilComponentService.updateFlow();
        }
        log.info("修复流程【{}】成功", serviceName);
        return JsonResult.ok();
    }

    /**
     * 修复应用
     *
     * @param serviceName
     * @return
     */
    @RequestMapping("/fixApp/{serviceName}")
    public JsonResult fixApp(@PathVariable("serviceName") String serviceName) {
        if (serviceName.equals("fixTimeSeriesComponentService")) {
            fixTimeSeriesComponentService.updateApp();
        } else if (serviceName.equals("statusChangeRecognizeComponentService")) {
            statusChangeRecognizeComponentService.updateApp();
        } else if (serviceName.equals("fixFormulaCalculateComponentService")) {
            fixFormulaCalculateComponentService.updateApp();
        } else if (serviceName.equals("fixFormulaCalculateMutilComponentService")) {
            fixFormulaCalculateMutilComponentService.updateApp();
        }
        log.info("修复应用【{}】成功", serviceName);
        return JsonResult.ok();
    }
}