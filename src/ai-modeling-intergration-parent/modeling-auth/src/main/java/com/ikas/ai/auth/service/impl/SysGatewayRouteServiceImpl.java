package com.ikas.ai.auth.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.auth.dao.SysGatewayRouteDao;
import com.ikas.ai.auth.model.SysGatewayRoute;
import com.ikas.ai.auth.service.SysGatewayRouteService;
import com.ikas.ai.common.constant.CacheConstants;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.redis.utils.JedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 路由网关服务
 * @author dbh
 */
@Slf4j
@Service
public class SysGatewayRouteServiceImpl extends ServiceImpl<SysGatewayRouteDao, SysGatewayRoute> implements SysGatewayRouteService {

    private static final String STRING_STATUS = "status";

    @Resource
    private SysGatewayRouteDao sysGatewayRouteDao;

    @Override
    public void addRoute2Redis(String key) {
        LambdaQueryWrapper<SysGatewayRoute> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(SysGatewayRoute::getCreateTime);
        List<SysGatewayRoute> ls = sysGatewayRouteDao.selectList(queryWrapper);
        JedisUtil.setJson(key, JSON.toJSONString(ls));
    }

    @Override
    public void deleteById(String id) {
        this.removeById(id);
        this.resreshRouter(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAll(JSONObject json) {
        log.info("--gateway 路由配置修改--");
        try {
            json = json.getJSONObject("router");
            Long id = json.getLong("id");
            SysGatewayRoute route;
            if(id == null){
                route = SysGatewayRoute.builder().build();
            }else{
                route = getById(id);
            }
            if (ObjectUtil.isEmpty(route)) {
                route =  SysGatewayRoute.builder().build();
            }
            route.setRouterId(json.getString("routerId"));
            route.setName(json.getString("name"));
            route.setPredicates(json.getString("predicates"));
            String filters = json.getString("filters");
            if (ObjectUtil.isEmpty(filters)) {
                filters = "[]";
            }
            route.setFilters(filters);
            route.setUri(json.getString("uri"));
            if (json.get(STRING_STATUS) == null) {
                route.setStatus(1);
            } else {
                route.setStatus(json.getInteger(STRING_STATUS));
            }
            this.saveOrUpdate(route);
            resreshRouter(null);
        } catch (Exception e) {
            log.error("路由配置解析失败", e);
            resreshRouter(null);
            e.printStackTrace();
        }
    }

    /**
     * 更新redis路由缓存
     */
    private void resreshRouter(String delRouterId) {
        //更新redis路由缓存
        addRoute2Redis(CacheConstants.GATEWAY_ROUTES);
        Map<String,Object> params = new HashMap<>();
        params.put(GlobalConstants.HANDLER_NAME, GlobalConstants.LODER_ROUDER_HANDLER);
        params.put("delRouterId", delRouterId);
        //刷新网关
        JedisUtil.publish(GlobalConstants.REDIS_TOPIC_NAME, JSONObject.toJSONString(params));
    }

    @Override
    public void clearRedis() {
        JedisUtil.setJson(CacheConstants.GATEWAY_ROUTES, null);
    }


}
