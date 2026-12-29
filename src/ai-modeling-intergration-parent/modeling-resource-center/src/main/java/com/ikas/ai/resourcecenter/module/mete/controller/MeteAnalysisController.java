package com.ikas.ai.resourcecenter.module.mete.controller;

import cn.hutool.core.lang.Assert;
import com.ikas.ai.BaseController;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.mete.model.dto.MeteAnalysisExecuteDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteAnalysisParentVO;
import com.ikas.ai.resourcecenter.module.mete.service.MeteAnalysisService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 测点对比分析控制类
 * @author dbh
 */
@RestController
@RequestMapping("/mete/analysis")
public class MeteAnalysisController extends BaseController {

    @Resource
    private MeteAnalysisService meteAnalysisService;


    /**
     * 执行分析
     * @param meteAnalysisExecuteDTO
     * @return
     */
    @PostMapping("/execute")
    public JsonResult execute(@RequestBody @Valid MeteAnalysisExecuteDTO meteAnalysisExecuteDTO){
        if(meteAnalysisExecuteDTO.getAnalysisType() == 0){
            Assert.isTrue(null != meteAnalysisExecuteDTO.getColumnX(), "X通用点名必填");
        }
        MeteAnalysisParentVO vo = meteAnalysisService.execute(meteAnalysisExecuteDTO);
        return JsonResult.ok(vo);
    }


}
