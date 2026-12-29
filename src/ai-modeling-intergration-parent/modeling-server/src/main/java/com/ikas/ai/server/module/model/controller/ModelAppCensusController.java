package com.ikas.ai.server.module.model.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.flow.enums.PublishAppType;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.service.ModelAppService;
import com.ikas.ai.server.module.model.service.ModelCensusService;
import com.ikas.ai.server.module.project.service.ModelProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.Date;

@RestController
@RequestMapping("/census")
public class ModelAppCensusController {

    @Autowired
    ModelAppService modelAppService;

    @Autowired
    ModelProjectService modelProjectService;

    @Autowired
    ModelCensusService modelCensueService;

    /**
     * 统计应用运行状态，三种类型分别为batch，flow，sync
     * @return
     */
    @GetMapping("/observe")
    public JsonResult modelAppCensus(@RequestParam(value = "projectId",required = false) Long projectId,@RequestParam(value = "flowId",required = false)Long flowId){
        JSONObject resultJson = new JSONObject();
        JSONObject batchJson = new JSONObject();

        batchJson.put("running",
                modelAppService.count(getQueryWrapper(PublishAppType.BATCH,true,projectId,flowId))
        );

        batchJson.put("stopped",
                modelAppService.count(getQueryWrapper(PublishAppType.BATCH,false,projectId,flowId))
        );
        JSONObject flowJson = new JSONObject();
        flowJson.put("running",
                modelAppService.count(getQueryWrapper(PublishAppType.FLOW,true,projectId,flowId))
        );

        flowJson.put("stopped",
                modelAppService.count(getQueryWrapper(PublishAppType.FLOW,false,projectId,flowId))
        );
        JSONObject syncJson = new JSONObject();
        syncJson.put("running",
                modelAppService.count(getQueryWrapper(PublishAppType.SYNC,true,projectId,flowId))
        );

        syncJson.put("stopped",
                modelAppService.count(getQueryWrapper(PublishAppType.SYNC,false,projectId,flowId))
        );

        resultJson.put("batch",batchJson);
        resultJson.put("flow",flowJson);
        resultJson.put("sync",syncJson);
        return JsonResult.ok(resultJson);
    }

    private LambdaQueryWrapper getQueryWrapper(PublishAppType appType,Boolean isRunning,Long projectId,Long flowId){
        LambdaQueryWrapper<ModelApp> wrapper = new LambdaQueryWrapper<ModelApp>()
                .eq(ModelApp::getTenantId, LoginHelper.getLoginUser().getTenantId());
        if (projectId != null){
            wrapper.eq(ModelApp::getProjectId,projectId);
        }
        if (flowId != null){
            wrapper.eq(ModelApp::getFlowId,flowId);
        }
        wrapper
                .eq(ModelApp :: getType,appType.getType());
        if (isRunning){
            wrapper
                    .eq(ModelApp :: getStatus,2);
        }
        else {
            wrapper
                    .ne(ModelApp :: getStatus,2);
        }
        return wrapper;
    }

    /**
     * 获取node的历史数据,目前暂未确定最大时间限制
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param flowId 流程ID
     * @param nodeId 节点的ID
     * @param label 节点上标签的ID
     * @return
     * @throws SQLException
     */
    @GetMapping("/getNodeLabelDataLog")
    public JsonResult getNodeLabelDataLog(
            @RequestParam(required = false) Date startTime,
            @RequestParam(required = false) Date endTime,
            @RequestParam(required = false) Long flowId,
            @RequestParam(required = false) Long nodeId,
            @RequestParam(required = false) String label,
            @RequestParam(required = false) String instanceId
            ) throws SQLException {
        return JsonResult.ok(modelCensueService.getDataLogByNodeLabel(
                startTime,
                endTime,
                flowId,
                nodeId,
                instanceId,
                label
        ));
    }

}
