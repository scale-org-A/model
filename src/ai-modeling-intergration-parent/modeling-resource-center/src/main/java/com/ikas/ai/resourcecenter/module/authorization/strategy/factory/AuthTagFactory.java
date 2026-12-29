package com.ikas.ai.resourcecenter.module.authorization.strategy.factory;

import com.ikas.ai.enums.BaseEnum;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTagEnum;
import com.ikas.ai.resourcecenter.module.authorization.strategy.AuthTagProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class AuthTagFactory {

    private static final Map<AuthTagEnum, AuthTagProvider> POOL = new EnumMap(AuthTagEnum.class);


    @Autowired(required = false)
    private void initPOOL(List<AuthTagProvider> ploys){
        Optional.ofNullable(ploys).ifPresent(list -> list.forEach(p -> POOL.put(p.key(), p)));
    }

    /**
     * 获取策略
     * @param code 编码
     * @return java.util.Optional<com.ikas.ai.server.module.data.service.ploy.DatasourcePloy>
     */
    public Optional<AuthTagProvider> get(String code) {
        return BaseEnum.of(AuthTagEnum.class, code).map(POOL::get);
    }
}
