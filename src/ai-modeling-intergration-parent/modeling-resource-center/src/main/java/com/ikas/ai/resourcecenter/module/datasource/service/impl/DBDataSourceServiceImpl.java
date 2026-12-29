package com.ikas.ai.resourcecenter.module.datasource.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.Consts;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.feign.RemoteResourceReferenceClient;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.PageUtil;
import com.ikas.ai.enums.BaseEnum;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.common.pojo.TreeNodeVO;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDBDao;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDao;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.Authorization;
import com.ikas.ai.resourcecenter.module.authorization.model.AuthorizationDB;
import com.ikas.ai.resourcecenter.module.authorization.service.AuthorizationService;
import com.ikas.ai.resourcecenter.module.datasource.dao.DataSourceCountTablesDao;
import com.ikas.ai.resourcecenter.module.datasource.dao.DataSourceDAO;
import com.ikas.ai.resourcecenter.module.datasource.dao.DriverDAO;
import com.ikas.ai.resourcecenter.module.datasource.enums.*;
import com.ikas.ai.resourcecenter.module.datasource.handler.DBDataSourceHandler;
import com.ikas.ai.resourcecenter.module.datasource.model.DataSourceCountTables;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.*;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.Driver;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.ColumnVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.STableTagInfoVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.TableInfoVO;
import com.ikas.ai.resourcecenter.module.datasource.service.DBDataSourceService;
import com.ikas.ai.resourcecenter.module.datasource.service.DataProviderService;
import com.ikas.ai.resourcecenter.module.mete.service.MeteService;
import com.ikas.ai.resourcecenter.module.workgroup.service.ISysWorkGroupUserService;
import com.ikas.ai.resourcecenter.utils.CommonUtil;
import com.ikas.dataprovider.manager.DataProviderManager;
import com.ikas.dataprovider.model.DataProviderSource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.sql.SQLException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/8 16:56
 * @version: V1.0
 */
@Slf4j
@Service
@SuppressWarnings("all")
public class DBDataSourceServiceImpl extends ServiceImpl<DataSourceDAO, DataSource> implements DBDataSourceService {
    private final String FIELD_DATASOURCE_CONFIG = "config";
    @Resource
    ISysWorkGroupUserService workGroupUserService;
    @Resource
    private DriverDAO driverDAO;
    @Resource
    private DataSourceDAO dataSourceDAO;
    @Resource
    private DataProviderService dataProviderService;
    @Resource
    private AuthorizationService authorizationService;
    @Resource
    private MeteService meteService;
    @Resource
    private DataSourceCountTablesDao dataSourceCountTablesDao;
    @Resource
    private DataProviderManager dataProviderManager;
    @Resource
    private RemoteResourceReferenceClient remoteResourceReferenceClient;
    @Resource
    private AuthorizationDBDao authorizationDBDao;
    @Resource
    private AuthorizationDao authorizationDao;
    @Resource
    private DBDataSourceHandler dbDataSourceHandler;

    private Pattern prestoPattern = Pattern.compile("jdbc:presto://[\\w.]+:\\d+/([\\w]+).*");

    @Override
    public List<DataSource> listSources(DataSourceQueryDTO dto) {
        //获取当前登录用户信息
        SysUser user = LoginHelper.getLoginUser();
        CommonUtil.checkUser(user);
        //获取用户的工作组列表
        List<Long> userWorkGroupIds = workGroupUserService.getUserWorkGroupIds(user.getId());
        return dataSourceDAO.listSpecificDataSourceByUser(user, DataSourceTypeEnum.JDBC.name(), dto, userWorkGroupIds);
    }

    @Override
    public List<DataSource> searchSources(DataSourceQueryDTO dto) {
        //获取当前登录用户信息
        SysUser user = LoginHelper.getLoginUser();
        CommonUtil.checkUser(user);
        //获取用户的工作组列表
        List<Long> userWorkGroupIds = workGroupUserService.getUserWorkGroupIds(user.getId());
        PageUtil.configPageHelper(dto.getPage(), dto.getSize(), dto.getOrderBy(), DefaultSortEnum.CREATE_TIME_DESC.sort);
        List<DataSource> sources = dataSourceDAO.listSpecificDataSourceByUser(user, DataSourceTypeEnum.JDBC.name(), dto, userWorkGroupIds);
        CommonUtil.datasourceCreaterCheck(user, sources);
        return sources;
    }

    @Override
    public DataSourceVO<JSONObject> findDataSource(Long objId) {
        DataSource entity = getById(objId);
        if (Objects.isNull(entity)) {
            return null;
        }
        DataSourceVO<JSONObject> vo = new DataSourceVO<>();
        BeanUtil.copyProperties(entity, vo, FIELD_DATASOURCE_CONFIG);
        vo.setConfig(JSONObject.parseObject(entity.getConfig()));
        return vo;
    }

    @Override
    public DataSource saveDataSource(DataSourceParamDTO dto) {
        DataSource entity = new DataSource();
        entity.setType(dto.getType());
        entity.setSubType(dto.getSubType());
        entity.setUseState(OpenedEnum.opened.code);
        copyAttributes(entity, dto);
        save(entity);
        return entity;
    }

    @Override
    public DataSource deleteDataSource(Long objId) {
        DataSource dataSource = getById(objId);
        if (Objects.isNull(dataSource)) {
            return null;
        }
        if (Objects.nonNull(dataSource.getUseState()) && OpenedEnum.isOpened(dataSource.getUseState())) {
            throw new BusinessException("数据库启用中，无法删除！！！");
        }
        //判断是否可以删除数据源
        JSONObject result = remoteResourceReferenceClient.tryDeleteDataSource(objId);
        int code = result.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = result.getString(Consts.JSON_RESULT_MSG);

        if (code != HttpStatus.OK.value()) {
            log.error("delete dataset failure: {}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("删除数据集失败"));
        }
        //删除数据源
        removeById(objId);
        //删除授权
        authorizationService.removeAuthByIds(AuthTypeEnum.JDBC, Arrays.asList(objId));
        //取消测点关联
        meteService.cancelAssociate(objId);
        return dataSource;

    }

    @Override
    public DataSource updateDataSource(DataSourceParamDTO dto) {
        DataSource entity = getById(dto.getId());
        if (Objects.isNull(entity)) {
            return null;
        }
        copyAttributes(entity, dto);
        updateById(entity);
        return entity;
    }


    @Override
    public void delete(List<Long> ids) {
        removeByIds(ids);
    }

    @Override
    public void testConnection() {
        List<DataSource> sources = list(new LambdaQueryWrapper<DataSource>()
                //这里只测试JDBC类型的数据源的连接状态
                .eq(true, DataSource::getType, DataSourceTypeEnum.JDBC.name()));
        List<Long> wrongIds = new ArrayList<>();
        List<Long> normalIds = new ArrayList<>();
        sources.parallelStream().forEach(s -> {
            try {
                dataProviderService.passwordHandle(s);
                DataProviderSource dataProviderSource = dataProviderService.parseDataProviderConfig(s);
                Object connection = dataProviderService.testConnection(dataProviderSource);
                if (Objects.nonNull(connection) || StringUtils.equals("true", connection.toString())) {
                    normalIds.add(s.getId());
                    //统计数据源下表数量信息
                    countDataBase(s, true);
                    //log.info("------------->数据源心跳检测成功------->");
                } else {
                    wrongIds.add(s.getId());
                    //连接失败，需要删除统计数据
                    countDataBase(s, false);
                    //log.info("------------->数据集心跳检测失败------->");
                }
            } catch (Exception e) {
                wrongIds.add(s.getId());
                //连接失败，需要删除统计数据
                countDataBase(s, false);
                log.error("-------------数据源心跳检测失败,原因是： " + e.getMessage() + "------------->");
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

    /**
     * 统计数据源相关表数量
     *
     * @param isTrue true：检测成功， false： 检测失败
     */
    private void countDataBase(DataSource sources, boolean isTrue) {
        Long tenantId = sources.getTenantId();
        Long dataSourceId = sources.getId();
        if (!isTrue) {
            LambdaQueryWrapper<DataSourceCountTables> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(DataSourceCountTables::getDataSourceId, dataSourceId);
            queryWrapper.eq(DataSourceCountTables::getTenantId, tenantId);
            dataSourceCountTablesDao.delete(queryWrapper);
            return;
        }
        try {
            DataProviderSource dataProviderSource = dataProviderService.parseDataProviderConfig(sources);
            Map<String, Object> map = dataProviderSource.getProperties();
            if (!map.isEmpty()) {
                Set<String> readAllDatabases = dataProviderManager.readAllDatabases(dataProviderSource);
                for (String database : readAllDatabases) {
                    String dbType = map.get("dbType") + "";
                    Set<String> readTables = dataProviderService.readTables(sources, database);
                    LambdaQueryWrapper<DataSourceCountTables> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.eq(DataSourceCountTables::getDataSourceId, dataSourceId);
                    queryWrapper.eq(DataSourceCountTables::getTenantId, tenantId);
                    DataSourceCountTables tables = dataSourceCountTablesDao.selectOne(queryWrapper);
                    if (tables == null) {
                        tables = new DataSourceCountTables();
                        tables.setDatabaseName(database);
                        tables.setDataSourceId(dataSourceId);
                        tables.setDatabaseType(dbType);
                        tables.setTableCount(readTables.size());
                        tables.setTenantId(tenantId);
                        tables.setUpdateTime(new Date());
                        dataSourceCountTablesDao.insert(tables);
                    } else {
                        tables.setDatabaseName(database);
                        tables.setDatabaseType(dbType);
                        tables.setTableCount(readTables.size());
                        tables.setUpdateTime(new Date());
                        dataSourceCountTablesDao.updateById(tables);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    private void copyAttributes(DataSource entity, DataSourceParamDTO dto) {
        entity.setName(dto.getName());
        entity.setRemark(dto.getRemark());
        entity.setLinkState(Objects.isNull(dto.getLinkState()) ? RunningStatusEnum.normal.code : dto.getLinkState());
        entity.setConfig(dto.getConfig());
        if (StrUtil.equalsIgnoreCase(entity.getSubType(), "PRESTO")) {
            JSONObject jsonObject = JSONObject.parseObject(dto.getConfig());
            String url = jsonObject.getString("url");
            Matcher matcher = prestoPattern.matcher(url);
            String catalogName = "从url中未提取到catalogName";
            if (matcher.matches()) {
                catalogName = matcher.group(1);
            }
            jsonObject.put("catalogName", catalogName);
            entity.setConfig(jsonObject.toJSONString());
        }
    }

    /**
     * @param objId    资源id
     * @param authType 授权类型
     * @return 被测点管理使用，已被授权给XXX 或者空
     */
    @Override
    public String checkAuth(Long objId, String authType) {
        //前端直接取的t_data_source中的type，将JDBC转为授权里的DATASOURCE类型
        if ("JDBC".equals(authType)) {
            authType = "DATASOURCE";
        }
        AuthTypeEnum tagEnum = BaseEnum.of(AuthTypeEnum.class, authType).get();
        Assert.notNull(tagEnum, "授权的类型不能为空");

        DataSource dataSource = getById(objId);
        Assert.notNull(dataSource, "数据源不能为空");

        StringBuilder result = new StringBuilder();
        boolean meteAssociateDatasource = meteService.meteAssociateDatasource(objId);
        String authScope = authorizationService.getAuthScope(objId, authType);
        if (meteAssociateDatasource) {
            result.append("被测点管理使用");
        }

        if (meteAssociateDatasource && StrUtil.isNotEmpty(authScope)) {
            result.append(",已授权给" + authScope);
        } else if (StrUtil.isNotEmpty(authScope)) {
            result.append("已授权给" + authScope);
        }
        return result.toString();
    }

    @Override
    public List<TreeNodeVO> getDBTree(String key) {
        SysUser user = LoginHelper.getLoginUser();
        Map<String, List<DataSource>> group = getAuthDataSource(user, key).stream().collect(Collectors.groupingBy(DataSource::getSubType));
        TreeNodeVO temporal = new TreeNodeVO("temporal", "temporal", "时序数据库", "DSGroup", new ArrayList<>());
        TreeNodeVO mpp = new TreeNodeVO("mpp", "mpp", "MPP数据库", "DSGroup", new ArrayList<>());
        TreeNodeVO relation = new TreeNodeVO("relation", "relation", "关系型数据库", "DSGroup", new ArrayList<>());
        TreeNodeVO query = new TreeNodeVO("query", "query", "大数据查询引擎", "DSGroup", new ArrayList<>());
        group.forEach((k, v) -> {
            TreeNodeVO node;
            switch (k.toLowerCase()) {
                case "tdengine":
                case "tdengine3":
                case "openplant":
                    node = temporal;
                    break;
                case "presto":
                    node = query;
                    break;
                case "doris":
                case "clickhouse":
                    node = mpp;
                    break;
                default:
                    node = relation;
                    break;
            }
            v.forEach(i -> node.addNode(new TreeNodeVO(i.getId() + "", i.getSubType(), i.getName(), "DSType", null)));
        });
        List<TreeNodeVO> vo = new ArrayList<>();
        vo.add(temporal);
//        vo.add(mpp);
//        vo.add(query);
//        vo.add(relation);
        return vo;
    }

    @Override
    public List<TableInfoVO> getDSTable(TableQueryDTO dto) {
        Long dsId = dto.getDatasourceId();
        DataSource dataSource = dataSourceDAO.selectById(dsId);
        Assert.notNull(dataSource, () -> new RuntimeException("数据源不能为空：" + dsId));
        Assert.isTrue(DataSourceTypeEnum.JDBC == dataSource.getType(), () -> new RuntimeException("仅支持JDBC类型数据源：" + dsId));
        dto.setType(TableTypeEnum.STABLE);
        return dbDataSourceHandler.tables(dataSource, dto);
    }

    @Override
    public List<ColumnVO> getTableTitle(Long datasourceId, String tableName) {
        DataSource dataSource = dataSourceDAO.selectById(datasourceId);
        Assert.notNull(dataSource, () -> new RuntimeException("数据源不能为空：" + datasourceId));
        return dbDataSourceHandler.title(dataSource, tableName);
    }

    @Override
    public List<STableTagInfoVO> getSTableTags(STableTagQueryDTO dto) {
        Long dsId = dto.getDatasourceId();
        DataSource dataSource = dataSourceDAO.selectById(dsId);
        Assert.notNull(dataSource, () -> new RuntimeException("数据源不能为空：" + dsId));
        return dbDataSourceHandler.tableTags(dataSource, dto);
    }

    @Override
    public Driver selectOne(String dbName) {
        LambdaQueryWrapper<Driver> queryWrapper = new LambdaQueryWrapper<Driver>().eq(Driver::getName, dbName);
        return driverDAO.selectOne(queryWrapper);
    }

    private List<DataSource> getAuthDataSource(SysUser user, String key) {
        List<Long> groupIds = workGroupUserService.getUserWorkGroupIds(user.getId());
        List<Object> objIds = authorizationDBDao.selectObjs(new QueryWrapper<AuthorizationDB>()
                .select("DISTINCT authorization_id")
                .lambda()
                .eq(AuthorizationDB::getTenantId, user.getTenantId())
                .and(
                        l -> l.eq(AuthorizationDB::getUserId, user.getId())
                                .or()
                                .eq(user.getOrgId() != null, AuthorizationDB::getOrgId, user.getOrgId())
                                .or()
                                .in(CollUtil.isNotEmpty(user.getRoleIds()), AuthorizationDB::getRoleId, user.getRoleIds())
                                .or()
                                .in(CollUtil.isNotEmpty(groupIds), AuthorizationDB::getGroupId, groupIds)
                ));
        //根据authorization_id查询datasourceId
        LambdaQueryChainWrapper<Authorization> wrapper = new LambdaQueryChainWrapper<>(authorizationDao);
        List<Long> idList = wrapper.in(CollectionUtils.isNotEmpty(objIds), Authorization::getId, objIds)
                .list()
                .stream()
                .map(i -> i.getObjectId())
                .distinct().collect(Collectors.toList());
        return dataSourceDAO.selectList(new QueryWrapper<DataSource>()
                .select("DISTINCT `id`, `name`, `sub_type`")
                .lambda()
                .like(StrUtil.isNotBlank(key), DataSource::getName, key)
                .and(
                        l -> l.eq(DataSource::getCreateBy, user.getUserName())
                                .or()
                                .in(CollUtil.isNotEmpty(idList), DataSource::getId, idList)
                )
                .eq(DataSource::getTenantId, user.getTenantId())
                .eq(DataSource::getType, DataSourceTypeEnum.JDBC)
                .eq(DataSource::getUseState, GlobalConstants.STATUS_1)
        );
    }
}
