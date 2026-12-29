package com.ikas.ai.utils;

import cn.hutool.core.util.ClassUtil;
import com.ikas.ai.enums.BaseEnum;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.ploy.BasePloy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 策略工厂
 *
 * @author ly
 */
public class PloyUtils {

    private static final Map<Class<?>, Map<BaseEnum<?, ?>, BasePloy<BaseEnum<?, ?>>>> POOL = new HashMap<>();

    private PloyUtils() {
    }

    /**
     * 初始化策略池
     *
     * @param ploys 策略集合
     * @author ly
     */
    @SuppressWarnings("unchecked")
    public static void init(List<BasePloy<?>> ploys) {
        Optional.ofNullable(ploys).ifPresent(list -> list.forEach(p ->
                POOL.compute(p.key().getClass(), (clz, map) -> {
                    if (map == null) {
                        map = new HashMap<>(2 * clz.getEnumConstants().length);
                    }

                    BasePloy<BaseEnum<?, ?>> old = map.put(p.key(), (BasePloy<BaseEnum<?, ?>>) p);
                    if (old != null) {
                        throw new BusinessException("Error init ploy's pool, key is duplication of "
                                + old.getClass() + " and " + p.getClass());
                    }
                    return map;
                })));
    }

    /**
     * 获取某个策略 - 使用前请先将调用init
     *
     * @param clz   枚举类
     * @param value 枚举指
     * @author ly
     * @see PloyUtils#init(List)
     */
    @SuppressWarnings("unchecked")
    public static <T, E extends BasePloy<?>, R> R get(Class<E> clz, T value) {
        Class<? extends BaseEnum<?, ?>> typeArgument = (Class<? extends BaseEnum<?, ?>>) ClassUtil.getTypeArgument(clz);
        return (R) Optional.ofNullable(POOL.get(typeArgument))
                .flatMap(map -> BaseEnum.of(typeArgument, value).map(map::get))
                .map(Object.class::cast)
                .orElse(null);
    }
}
