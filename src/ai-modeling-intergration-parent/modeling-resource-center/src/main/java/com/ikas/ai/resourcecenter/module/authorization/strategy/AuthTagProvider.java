package com.ikas.ai.resourcecenter.module.authorization.strategy;

import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTagEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.AuthorizationCommonReqDTO;

import java.util.List;
import java.util.Set;

public interface AuthTagProvider {

    AuthTagEnum key();

    void handleAuthTag(List<AuthorizationCommonReqDTO> entryValue, Set<AuthorizationCommonReqDTO> dtoSet, StringBuilder authRange);
}