package com.ikas.ai.resourcecenter.module.datasource.cache;

import cn.hutool.core.collection.CollUtil;
import com.ikas.ai.resourcecenter.module.datasource.enums.RunningStatusEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.ApiDataSourceAccessDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.ApiDataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.ApiDataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceVO;
import com.ikas.ai.resourcecenter.module.datasource.service.impl.ApiDataSourceServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @desc: API数据源缓存
 * @author: wx
 * @date: 2023/7/6 18:56
 * @version: V1.0
 */
//@Primary
//@Service("apiDataSourceCacheService")
public class ApiDataSourceCacheService extends ApiDataSourceServiceImpl {
    private static final Logger logger = LoggerFactory.getLogger(ApiDataSourceCacheService.class);
    private static final String CACHE_KEY = "cache:resource:api";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public DataSourceVO<ApiDataSource> addApiDataSource(DataSourceDTO<ApiDataSourceDTO> dto) {
        DataSourceVO<ApiDataSource> vo = super.addApiDataSource(dto);
        redisTemplate.opsForHash().put(CACHE_KEY, vo.getId(), vo);
        logger.info("添加API数据源缓存：{}", vo.getId());
        return vo;
    }

    @Override
    public DataSourceVO<ApiDataSource> deleteApiDataSource(Long id) {
        DataSourceVO<ApiDataSource> vo = super.deleteApiDataSource(id);
        redisTemplate.opsForHash().delete(CACHE_KEY, vo.getId());
        logger.info("删除API数据源缓存：{}", vo.getId());
        return vo;
    }

    @Override
    public DataSourceVO<ApiDataSource> updateApiDataSource(DataSourceDTO<ApiDataSourceDTO> dto) {
        DataSourceVO<ApiDataSource> vo = super.updateApiDataSource(dto);
        redisTemplate.opsForHash().put(CACHE_KEY, vo.getId(), vo);
        logger.info("更新API数据源缓存：{}", vo.getId());
        return vo;
    }

    @Override
    public DataSourceVO<ApiDataSource> getApiDataSource(Long id) {
        DataSourceVO<ApiDataSource> vo = (DataSourceVO<ApiDataSource>) redisTemplate.opsForHash().get(CACHE_KEY, id);
        if (vo == null) {
            vo = super.getApiDataSource(id);
            DataSourceVO<ApiDataSource> temp = vo;
//            if (temp == null) {   // 本系统没必要
//                temp = new DataSourceVO<>();
//            }
            if (temp != null) {
                redisTemplate.opsForHash().put(CACHE_KEY, id, temp);
                logger.info("更新（GET）API数据源缓存：{}", id);
            }
        }
        return vo;
    }

//    @Override
//    public List<DataSource> listApiDataSource(DataSourceQueryDTO dto) {
//        List<DataSource> dataSources = super.listApiDataSource(dto);
//        Map<Object, DataSource> map = new HashMap<>();
//        List<Object> ids = new ArrayList<>();
//        for (DataSource dataSource : dataSources) {
//            map.put(dataSource.getId(), dataSource);
//        }
//        List<Object> cacheObjs = redisTemplate.opsForHash().multiGet(CACHE_KEY, ids);
//        if (CollUtil.isNotEmpty(cacheObjs)) {
//            for (Object cacheObj : cacheObjs) {
//                DataSourceVO<ApiDataSourceVO> vo = (DataSourceVO<ApiDataSourceVO>) cacheObj;
//                DataSource dataSource = map.get(vo.getId());
//                if (dataSource != null) {
//                    dataSource.setLinkState(vo.getLinkState());
//                }
//            }
//        }
//        return dataSources;
//    }

    public List<DataSourceVO<ApiDataSource>> loadAllApiDataSource(DataSourceQueryDTO dto) {
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(CACHE_KEY);
        List<DataSourceVO<ApiDataSource>> list;
        if (CollUtil.isNotEmpty(entries)) {
            list = new ArrayList<>(entries.size());
            for (Map.Entry<Object, Object> entry : entries.entrySet()) {
                list.add((DataSourceVO<ApiDataSource>) entry.getValue());
            }
        } else {
            List<DataSource> all = list();
            list = all.stream().map(this::trans).collect(Collectors.toList());
        }
        return list;
    }

    @Override
    public String accessApiDataSource(ApiDataSourceAccessDTO dto) {
        try {
            String result = super.accessApiDataSource(dto);
            DataSourceVO<ApiDataSource> vo = trans(getById(dto.getId()));
            vo.setLinkState(RunningStatusEnum.normal.code);
            redisTemplate.opsForHash().put(CACHE_KEY, vo.getId(), vo);
            return result;
        } catch (Exception e) {
            DataSource dataSource = getById(dto.getId());
            if (dataSource != null) {
                DataSourceVO<ApiDataSource> vo = trans(dataSource);
                vo.setLinkState(RunningStatusEnum.wrong.code);
                redisTemplate.opsForHash().put(CACHE_KEY, vo.getId(), vo);
            }
            throw e;
        }
    }
}
