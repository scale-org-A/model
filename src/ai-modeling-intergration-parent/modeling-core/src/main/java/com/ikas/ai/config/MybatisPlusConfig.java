package com.ikas.ai.config;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.github.pagehelper.PageHelper;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.ReflectionException;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.Date;
import java.util.Objects;
import java.util.Properties;


/**
 * ==============================================================================================
 * ========MapperScan中内容不要乱写，不要把mapper之外的bean扫入了，否则会被mybatis-plus当成mapper=========
 * ==============================================================================================
 */
@Slf4j
@Primary
@Configuration
@MapperScan(value = {"com.ikas.ai.*.dao", "com.ikas.ai.*.module.*.dao", "com.ikas.ai.base"})
public class MybatisPlusConfig implements MetaObjectHandler {

    // 最新版 配置分页插件
    @Bean(name = "mybatisPlusInterceptor")
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 开启分页
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        // 开启乐观锁
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        return interceptor;
    }


    @Bean(name = "pageHelper")
    public PageHelper pageHelper() {
        PageHelper pageHelper = new PageHelper();
        Properties properties = new Properties();
        //把这个设置为true，会带RowBounds第一个参数offset当成PageNum使用
        properties.setProperty("offsetAsPageNum", "true");
        //设置为true时，使用RowBounds分页会进行count查询
        properties.setProperty("rowBoundsWithCount", "true");
        properties.setProperty("reasonable", "true");
        pageHelper.setProperties(properties);
        return pageHelper;
    }

    /**
     * 获取当前用户租户id
     * @return
     */
    private Long getTenantId() {
        if (!StpUtil.isLogin()) {
            return null;
        }
        Object tenantId = LoginHelper.getTenantId();
        if (Objects.isNull(tenantId)) {
            return null;
        }
        return Long.valueOf(String.valueOf(tenantId));
    }

    /**
     * 获取登录账号
     *
     * @return
     */
    private String getUserName() {
        Object o = LoginHelper.getLoginUser();
        if (!Objects.isNull(o)) {
            SysUser sysUser = (SysUser) o;
            return sysUser.getUserName();
        }
        return null;
    }

    /**
     * 插入数据自动填充
     *
     * @param metaObject 元对象
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        try {
            Object originalObject = metaObject.getOriginalObject();
            JSONObject jsonObject = JSONObject.parseObject(JSON.toJSONString(originalObject));

            if (metaObject.hasSetter("createBy")) {
                if (!jsonObject.isEmpty() && !jsonObject.containsKey("createBy")) {
                    String userName = this.getUserName();
                    this.setFieldValByName("createBy", userName, metaObject);
                }
            }

            if (metaObject.hasSetter("updateBy")) {
                if (!jsonObject.isEmpty() && !jsonObject.containsKey("updateBy")) {
                    String userName = this.getUserName();
                    this.setFieldValByName("updateBy", userName, metaObject);
                }
            }

            if (metaObject.hasSetter("tenantId")) {
                if (!jsonObject.isEmpty() && !jsonObject.containsKey("tenantId")) {
                    this.setFieldValByName("tenantId", getTenantId(), metaObject);
                }
            }

            Date now = new Date();
            this.setFieldValByName("createTime", now, metaObject);
            this.setFieldValByName("updateTime", now, metaObject);
        } catch (ReflectionException var3) {
            var3.printStackTrace();
            log.error("CustomMetaObjectHandler处理过程中无相关字段，不做处理");
        }
    }

    /**
     * 更新数据填充
     * @param metaObject 元对象
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        try {
            Object originalObject = metaObject.getOriginalObject();
            JSONObject jsonObject = JSONObject.parseObject(JSON.toJSONString(originalObject));

            if (metaObject.hasSetter("updateBy")) {
                if (!jsonObject.isEmpty() && !jsonObject.containsKey("updateBy")) {
                    this.setFieldValByName("updateBy", this.getUserName(), metaObject);
                }
            }

            if (metaObject.hasSetter("tenantId")) {
                if (!jsonObject.isEmpty() && !jsonObject.containsKey("tenantId")) {
                    this.setFieldValByName("tenantId", getTenantId(), metaObject);
                }
            }

            this.setFieldValByName("updateTime", new Date(), metaObject);
        } catch (ReflectionException var3) {
            log.error("CustomMetaObjectHandler处理过程中无相关字段，不做处理");
        }
    }
}