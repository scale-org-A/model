package com.ikas.ai.resourcecenter.module.authorization.strategy.impl.tag;

import com.ikas.ai.common.model.WorkGroup;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTagEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.AuthorizationCommonReqDTO;
import com.ikas.ai.resourcecenter.module.authorization.strategy.AuthTagProvider;
import com.ikas.ai.resourcecenter.module.workgroup.dao.SysWorkGroupDao;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

@Component
public class GroupAuthTagProvider implements AuthTagProvider {

    @Resource
    private SysWorkGroupDao sysWorkGroupDao;

    @Override
    public AuthTagEnum key() {
        return AuthTagEnum.GROUP;
    }

    @Override
    public void handleAuthTag(List<AuthorizationCommonReqDTO> entryValue, Set<AuthorizationCommonReqDTO> dtoSet, StringBuilder authRange) {
        for (int i = 0; i < entryValue.size(); i++) {
            AuthorizationCommonReqDTO authorizationReqDTO = entryValue.get(i);
            Long groupId = authorizationReqDTO.getGroupId();
            if(groupId != null){
                AuthorizationCommonReqDTO dto = AuthorizationCommonReqDTO.builder()
                        .type(key().name().toLowerCase())
                        .groupId(groupId)
                        .userId(0L)
                        .build();
                dtoSet.add(dto);
                WorkGroup workGroup = sysWorkGroupDao.selectById(groupId);
                if(workGroup != null){
                    authRange.append(workGroup.getName() + ";");
                }
            }
        }
    }

}