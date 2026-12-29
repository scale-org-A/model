package com.ikas.ai.server.module.flow.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * @Description: 流程资源更新dto
 * @Author: qi.yilai
 * @Date: 2023/10/18 17:44
 * @Version: 1.0.0
 **/
@Data
public class ModelProcResourceDTO {

    private JSONObject flowResource;

    private String mode;
}
