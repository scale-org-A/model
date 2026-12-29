package com.ikas.ai.resourcecenter.module.authorization.strategy.impl.tag;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.feign.RemoteUserService;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTagEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.AuthorizationCommonReqDTO;
import com.ikas.ai.resourcecenter.module.authorization.strategy.AuthTagProvider;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;


@Component
public class OrgAuthTagProvider implements AuthTagProvider {

    @Resource
    private RemoteUserService remoteUserService;

    @Override
    public AuthTagEnum key() {
        return AuthTagEnum.ORG;
    }

    @Override
    public void handleAuthTag(List<AuthorizationCommonReqDTO> entryValue, Set<AuthorizationCommonReqDTO> dtoSet, StringBuilder authRange) {
        for (int i = 0; i < entryValue.size(); i++) {
            AuthorizationCommonReqDTO authorizationReqDTO = entryValue.get(i);
            Long orgId = authorizationReqDTO.getOrgId();
            Long userId = authorizationReqDTO.getUserId();
            if(orgId != null || userId != null){
                AuthorizationCommonReqDTO dto = AuthorizationCommonReqDTO.builder()
                        .type(key().name().toLowerCase())
                        .orgId(orgId != null? orgId : 0L)
                        .userId(userId != null ? userId : 0L)
                        .build();
                dtoSet.add(dto);
                JSONObject jsonObject = remoteUserService.getUserById(userId);
                JSONObject data = jsonObject.getJSONObject("data");
                if(data != null && !data.isEmpty()){
                    if(StringUtil.isNotBlank(data.getString("realName"))){
                        authRange.append(data.getString("realName") + ";");
                    }
                }
            }
        }
    }


}
