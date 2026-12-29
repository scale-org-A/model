package com.ikas.ai.server.module.data.service.ploy;

import com.ikas.ai.enums.BaseEnum;
import com.ikas.ai.server.module.data.enums.DataSourceTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 数据库工厂
 *
 * @author ly
 */
@Component
public class DsPloyFactory {

    private static final Map<DataSourceTypeEnum, DsPloy> POOL = new EnumMap<>(DataSourceTypeEnum.class);

    /**
     * 初始化策略池
     *
     * @param ploys 策略集合
     * @author ly
     */
    @Autowired(required = false)
    private void initPool(List<DsPloy> ploys) {
        Optional.ofNullable(ploys).ifPresent(list -> list.forEach(p -> POOL.put(p.key(), p)));
    }

    /**
     * 获取策略
     *
     * @param code 编码
     * @return java.util.Optional<com.ikas.ai.server.module.data.service.ploy.DatasourcePloy>
     * @author ly
     */
    public Optional<DsPloy> get(Integer code) {
        return BaseEnum.of(DataSourceTypeEnum.class, code).map(POOL::get);
    }
}
