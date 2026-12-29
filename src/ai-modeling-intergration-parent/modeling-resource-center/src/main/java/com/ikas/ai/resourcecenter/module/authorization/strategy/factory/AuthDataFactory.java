package com.ikas.ai.resourcecenter.module.authorization.strategy.factory;

import com.ikas.ai.enums.BaseEnum;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.strategy.AuthDataProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class AuthDataFactory {

    private static final Map<AuthTypeEnum, AuthDataProvider> POOL = new EnumMap(AuthTypeEnum.class);


    @Autowired(required = false)
    private void initPOOL(List<AuthDataProvider> ploys){
        Optional.ofNullable(ploys).ifPresent(list -> list.forEach(p -> POOL.put(p.key(), p)));
    }

    /**
     * 获取策略
     * @param code 编码
     * @return java.util.Optional<com.ikas.ai.server.module.data.service.ploy.DatasourcePloy>
     */
    public Optional<AuthDataProvider> get(String code) {
        return BaseEnum.of(AuthTypeEnum.class, code).map(POOL::get);
    }

}
