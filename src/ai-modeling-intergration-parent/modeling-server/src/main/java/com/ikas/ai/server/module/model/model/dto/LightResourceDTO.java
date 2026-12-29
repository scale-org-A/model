package com.ikas.ai.server.module.model.model.dto;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * @ClassName: LightResourceDTO
 * @description: 轻量资源
 * @author: qi.yilai
 * @create: 2024-12-26 15:27
 */
@Data
public class LightResourceDTO {

    JSONObject lightResource;

    JSONArray supportModes;
}