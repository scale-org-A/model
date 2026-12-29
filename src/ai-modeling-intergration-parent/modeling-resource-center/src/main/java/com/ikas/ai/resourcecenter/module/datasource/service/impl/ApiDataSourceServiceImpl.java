package com.ikas.ai.resourcecenter.module.datasource.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.datasource.dao.DataSourceDAO;
import com.ikas.ai.resourcecenter.module.datasource.enums.ApiParamTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.OpenedEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.RunningStatusEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.ApiDataSourceAccessDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.ApiDataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.ApiDataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceVO;
import com.ikas.ai.resourcecenter.module.datasource.service.ApiDataSourceService;
import com.ikas.ai.resourcecenter.module.datasource.util.DSUtil;
import com.ikas.ai.resourcecenter.module.mete.service.MeteService;
import com.ikas.ai.resourcecenter.utils.OKHttp3Util;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @desc: API数据源 service
 * @author: wx
 * @date: 2023/7/5 19:36
 * @version: V1.0
 */
@Service
public class ApiDataSourceServiceImpl extends ServiceImpl<DataSourceDAO, DataSource> implements ApiDataSourceService {
    private static final Logger logger = LoggerFactory.getLogger(ApiDataSourceServiceImpl.class);
    private static final Pattern pattern = Pattern.compile("\\{(.+?)\\}");

    @Autowired
    private MeteService meteService;

    @Override
    public DataSourceVO<ApiDataSource> addApiDataSource(DataSourceDTO<ApiDataSourceDTO> dto) {
        DataSource dataSource = new DataSource();
        BeanUtils.copyProperties(dto, dataSource);
        ApiDataSourceDTO api = dto.getDetail();
        ApiDataSource config = new ApiDataSource();
        BeanUtils.copyProperties(api, config);
        dataSource.setConfig(JSONObject.toJSONString(config));
        dataSource.setType(DataSourceTypeEnum.API);
        save(dataSource);
        return trans(dataSource, config);
    }

    @Override
    @DSTransactional
    public DataSourceVO<ApiDataSource> deleteApiDataSource(Long id) {
        DataSource dataSource = getById(id);
        if (dataSource == null) {
            throw new BusinessException("删除API数据源不存在");
        }
        if (Objects.nonNull(dataSource.getUseState()) && OpenedEnum.isOpened(dataSource.getUseState())) {
            throw new BusinessException("API启用中，无法删除！！！");
        }

        // 删除权限表关联信息
        DSUtil.removeDSAuthorization(id);

        logger.info("删除API数据源：{}", JSONObject.toJSONString(dataSource));
        removeById(id);
        //取消测点关联
        meteService.cancelAssociate(id);
        return trans(dataSource);
    }

    @Override
    public DataSourceVO<ApiDataSource> updateApiDataSource(DataSourceDTO<ApiDataSourceDTO> dto) {
        DataSource dataSource = getById(dto.getId());
        if (dataSource == null) {
            throw new BusinessException("修改API数据源不存在");
        }
        String oldDataSource = JSONObject.toJSONString(dataSource);
        BeanUtils.copyProperties(dto, dataSource);
        ApiDataSourceDTO api = dto.getDetail();
        ApiDataSource config = new ApiDataSource();
        BeanUtils.copyProperties(api, config);
        dataSource.setConfig(JSONObject.toJSONString(config));
        String newDataSource = JSONObject.toJSONString(dataSource);
        logger.info("修改API数据源：{} --> {}", oldDataSource, newDataSource);
        updateById(dataSource);
        return trans(dataSource, config);
    }

    @Override
    public DataSourceVO<ApiDataSource> getApiDataSource(Long id) {
        DataSource dataSource = getById(id);
        if (dataSource == null) {
            throw new BusinessException("查看的API数据源不存在");
        }
        return trans(dataSource);
    }

    @Override
    public List<DataSource> listApiDataSource(DataSourceQueryDTO dto) {
        return list(new LambdaQueryWrapper<DataSource>()
                .select(DataSource::getId, DataSource::getName, DataSource::getLinkState, DataSource::getUseState, DataSource::getRemark, DataSource::getCreateBy, DataSource::getCreateTime)
                .eq(DataSource::getType, DataSourceTypeEnum.API)
                .eq(dto.getUseState() != null, DataSource::getUseState, dto.getUseState())
                .eq(StrUtil.isNotBlank(dto.getCreateBy()), DataSource::getCreateBy, dto.getCreateBy())
                .like(StrUtil.isNotBlank(dto.getName()), DataSource::getName, dto.getName()));
    }

    @Override
    public String accessApiDataSource(ApiDataSourceAccessDTO dto) {
        DataSource dataSource = getById(dto.getId());
        if (dataSource == null) {
            throw new BusinessException("访问API数据源不存在");
        }
        if (dataSource.getType() != DataSourceTypeEnum.API) {
            throw new BusinessException("访问数据源不是API类型");
        }

        if (!Objects.equals(dataSource.getLinkState(), RunningStatusEnum.normal.code)) {
            throw new BusinessException("当前数据源不可用");
        }

        // 解析默认参数
        ApiDataSourceDTO apiVO = JSONObject.parseObject(dataSource.getConfig(), ApiDataSourceDTO.class);
        Map<String, Object> defaultParams = new HashMap<>();
        if (StrUtil.isNotBlank(apiVO.getParams())) {
            String[] keyAndValues = apiVO.getParams().split(";");
            for (String keyAndValue : keyAndValues) {
                String[] kv = keyAndValue.split(",");
                if (kv.length == 3) {
                    defaultParams.put(kv[0], kv[2]);
                }
            }
        }

        // 补全路径参数
        Map<String, Object> params = dto.getParams();
        if (params == null) {
            params = new HashMap<>();
        }
        String url = apiVO.getUrl();
        Matcher matcher = pattern.matcher(apiVO.getUrl());
        while (matcher.find()) {
            String key = matcher.group(1);
            Object val = params.get(key);
            val = val == null ? defaultParams.get(key) : val;
            if (val == null) {
                throw new BusinessException("访问API数据源路径参数 " + key + " 为空");
            }
            url = url.replaceAll("\\{" + key + "\\}", val.toString());
        }

        // 填充查询参数
        defaultParams.putAll(params);
        StringBuilder sbf = new StringBuilder(url);
        sbf.append("?");
        for (Map.Entry<String, Object> entry : defaultParams.entrySet()) {
            sbf.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
        }
        url = sbf.toString();

        RequestBody requestBody = null;
        // 封装RequestBody
        if (apiVO.getMethod() != HttpMethod.GET) {
            if (apiVO.getParamType() == ApiParamTypeEnum.FORM) {
                MultipartBody.Builder builder = new MultipartBody.Builder().setType(MultipartBody.FORM);
                for (Map.Entry<String, Object> entry : defaultParams.entrySet()) {
                    builder.addFormDataPart(entry.getKey(), String.valueOf(entry.getValue()));
                }
                requestBody = builder.build();
            } else {
                requestBody = RequestBody.Companion.create(JSONObject.toJSONString(defaultParams), MediaType.Companion.parse("application/json;charset=utf-8"));
            }
        }

        // 创建Request对象
        Request request = null;
        switch (apiVO.getMethod()) {
            case GET:
                request = new Request.Builder().url(url).headers(Headers.of(apiVO.getHeader())).get().build();
                break;
            case POST:
                request = new Request.Builder().url(url).headers(Headers.of(apiVO.getHeader())).post(requestBody).build();
                break;
            case PUT:
                request = new Request.Builder().url(url).headers(Headers.of(apiVO.getHeader())).put(requestBody).build();
                break;
            case DELETE:
                request = new Request.Builder().url(url).headers(Headers.of(apiVO.getHeader())).delete(requestBody).build();
                break;
            default:
                throw new BusinessException("当前API数据源配置的请求方法 " + apiVO.getMethod().name() + " 不支持");
        }

        // 发起请求
        OkHttpClient client = OKHttp3Util.getInstance();
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                dataSource.setLinkState(RunningStatusEnum.normal.code);
                return response.body().string();
            } else {
                dataSource.setLinkState(RunningStatusEnum.wrong.code);
                logger.error("API数据源访问异常, id: {}, params: {}, code: {}, msg: {}", dto.getId(), JSONObject.toJSONString(defaultParams), response.code(), response.message());
                throw new RuntimeException("API数据源访问异常");
            }
        } catch (Exception e) {
            dataSource.setLinkState(RunningStatusEnum.wrong.code);
            throw new RuntimeException("API数据源访问异常", e);
        }
    }

    @Override
    @DSTransactional
    public void checkApiDataSource(int shardIndex, int shardTotal) {
        // SQL未走索引，数据量大了需优化
        List<DataSource> list = list(new QueryWrapper<DataSource>()
                .select("id", "config")
//                .eq("`id` % " + shardTotal, shardIndex)
                .eq("`type`", DataSourceTypeEnum.API.name())
                .eq("`use_state`", GlobalConstants.STATUS_1));

        // 检查API状态
        List<Long> wrongIds = new ArrayList<>();
        List<Long> normalIds = new ArrayList<>();
        list.parallelStream().forEach(i -> {
            DataSourceVO<ApiDataSource> vo = trans(i);
            if (checkApiDataSource(vo)) {
                normalIds.add(i.getId());
            } else {
                wrongIds.add(i.getId());
            }
        });

        // 修改API数据源状态
        if (CollUtil.isNotEmpty(normalIds)) {
            update(new LambdaUpdateWrapper<DataSource>().in(DataSource::getId, normalIds).set(DataSource::getLinkState, RunningStatusEnum.normal.code));
        }
        if (CollUtil.isNotEmpty(wrongIds)) {
            update(new LambdaUpdateWrapper<DataSource>().in(DataSource::getId, wrongIds).set(DataSource::getLinkState, RunningStatusEnum.wrong.code));
        }
    }

    @Override
    public boolean checkApiDataSource(Long id) {
        DataSource dataSource = getById(id);
        if (dataSource == null) {
            throw new BusinessException("访问API数据源不存在");
        }
        if (dataSource.getType() != DataSourceTypeEnum.API) {
            throw new BusinessException("访问数据源不是API类型");
        }
        DataSourceVO<ApiDataSource> vo = trans(dataSource);
        return checkApiDataSource(vo);
    }

    @Override
    public boolean checkApiDataSource(String url, HttpMethod method) {
        return DSUtil.checkUrlAvailability(url, method);
    }

    private boolean checkApiDataSource(DataSourceVO<ApiDataSource> vo) {
        ApiDataSource api = vo.getConfig();
        return DSUtil.checkUrlAvailability(api.getUrl(), api.getMethod());
    }

    protected DataSourceVO<ApiDataSource> trans(DataSource dataSource, ApiDataSource api) {
        DataSourceVO<ApiDataSource> dsVO = new DataSourceVO<>();
        BeanUtils.copyProperties(dataSource, dsVO);
        dsVO.setId(dataSource.getId());
        dsVO.setConfig(api);
        return dsVO;
    }

    protected DataSourceVO<ApiDataSource> trans(DataSource dataSource) {
        ApiDataSource config = JSONObject.parseObject(dataSource.getConfig(), ApiDataSource.class);
        return trans(dataSource, config);
    }

}
