package com.ikas.ai.resourcecenter.module.authorization.strategy.impl.tag;

import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTagEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.AuthorizationCommonReqDTO;
import com.ikas.ai.resourcecenter.module.authorization.strategy.AuthTagProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class UserAuthTagProvider implements AuthTagProvider {

    @Override
    public AuthTagEnum key() {
        return AuthTagEnum.USER;
    }

    @Override
    public void handleAuthTag(List<AuthorizationCommonReqDTO> entryValue, Set<AuthorizationCommonReqDTO> dtoSet, StringBuilder authRange) {

    }

}
