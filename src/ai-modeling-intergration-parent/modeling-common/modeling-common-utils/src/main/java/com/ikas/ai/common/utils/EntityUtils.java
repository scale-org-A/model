package com.ikas.ai.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.util.Optional;

/**
 * @auther: dbh
 * @description: 实体操作工具类
 */
@Slf4j
public class EntityUtils {

    /**
     * 判断你一个类是否存在某个属性（字段）
     *
     * @param fieldName 字段
     * @param obj   类对象
     * @return true:存在，false:不存在, null:参数不合法
     */
    public static Boolean isExistFieldName(String fieldName, Object obj) throws NoSuchFieldException {
        if (obj == null || StringUtils.isEmpty(fieldName)) {
            return null;
        }
        //获取这个类的所有属性
        Field[] fields = obj.getClass().getDeclaredFields();
        boolean flag = false;
        //循环遍历所有的fields
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(fieldName)) {
                flag = true;
                break;
            }
        }

        return flag;
    }

    /**
     * 判断实体是否有某个属性
     *
     * @param entityPath 实体全路径
     * @param attrName   属性名字
     * @return boolean
     */
    public static boolean isHaveAttr(String entityPath, String attrName) {
        Optional<String> epOptional = Optional.ofNullable(entityPath);
        if (!epOptional.isPresent()) {
            return false;
        }
        try {
            Class<?> aClass = Thread.currentThread().getContextClassLoader().loadClass(epOptional.get());
            Field[] fields = aClass.getDeclaredFields();
            for (Field field : fields) {
                if (attrName.equals(field.getName())) {
                    return true;
                }
            }
            return false;
        } catch (ClassNotFoundException e) {
            log.error("SystemSqlParser->isHaveAttr类加载异常:" + e.getMessage());
            return false;
        }
    }

}
