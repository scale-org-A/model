package com.ikas.ai.resourcecenter.module.datasource.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.model.SysDictItem;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.PageUtil;
import com.ikas.ai.common.utils.RSAUtils;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.datasource.dao.DataSourceDAO;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.DefaultSortEnum;
import com.ikas.ai.resourcecenter.module.datasource.handler.IDataSourceHandler;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDataQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TestExecuteParamDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.ColumnVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceDataVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceTreeVO;
import com.ikas.ai.resourcecenter.module.datasource.service.DataProviderService;
import com.ikas.ai.resourcecenter.module.datasource.service.DataSourceService;
import com.ikas.ai.resourcecenter.module.workgroup.service.ISysWorkGroupUserService;
import com.ikas.ai.resourcecenter.utils.CommonUtil;
import com.ikas.ai.resourcecenter.utils.PageExUtil;
import com.ikas.dataprovider.manager.DataProviderManager;
import com.ikas.dataprovider.model.DataProviderSource;
import com.ikas.dataprovider.utils.DBUrlUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/6/29 12:08
 * @version: V1.0
 */
@Slf4j
@Service
public class DataSourceServiceImpl extends ServiceImpl<DataSourceDAO, DataSource> implements DataSourceService, ApplicationContextAware {
    public final String TREE_SOURCE_ID = "sourceId";
    public final String TREE_DATABASE_LIST = "databaseList";
    public final String TREE_TABLE_LIST = "tableList";
    public final String TREE_DATABASE = "database";
    public final String TREE_TABLE = "table";
    public final String TREE_NAME = "name";
    public final String TREE_TABLE_LOCAL = "localTableName";
    public final String TREE_TABLE_CLUSTER = "clusterTableName";
    public final String FIELD_CREATE_TIME = "createTime";
    public final String DIR_MERGE = "merge";
    //    public final ExecutorService fixExecutors = Executors.newFixedThreadPool(10);
    //按照创建时间降序排序
    public final Comparator<JSONObject> DATASOURCE_TREE_COMPARATOR = (x, y) -> {
        if (x.getDate(FIELD_CREATE_TIME).before(y.getDate(FIELD_CREATE_TIME))) return 1;
        if (x.getDate(FIELD_CREATE_TIME).equals(y.getDate(FIELD_CREATE_TIME))) return 0;
        else return -1;
    };

    @Resource
    private ISysWorkGroupUserService workGroupUserService;

    @Resource
    private DataSourceDAO dataSourceDAO;

    @Resource
    private DataProviderManager dataProviderManager;

    @Resource
    private DataProviderService dataProviderService;

    @Value("${rsa.private.key}")
    private String privateKey;

    private final Map<DataSourceTypeEnum, IDataSourceHandler> handlers = new HashMap<>();

    @Override
    public List<DataSource> listSpecificDataSourceByUser(DataSourceQueryDTO dto) {
        Assert.notBlank(dto.getType().name(), "数据源类型为空!!!");
        SysUser user = LoginHelper.getLoginUser();
        PageUtil.configPageHelper(dto.getPage(), dto.getSize(), dto.getOrderBy(), DefaultSortEnum.CREATE_TIME_DESC.sort);
        List<DataSource> dataSourceList = dataSourceDAO.pageQuery(user, dto.getType().name(), dto);
        return CommonUtil.datasourceCreaterCheck(user, dataSourceList);
    }

    private void filterDataSource(List<DataSource> dataSourceList) {
        if (CollUtil.isNotEmpty(dataSourceList)) {
            Iterator<DataSource> iterator = dataSourceList.iterator();
            while (iterator.hasNext()) {
                DataSource dataSource = iterator.next();
                if (DataSourceTypeEnum.JDBC.equals(dataSource.getType())) {
                    //过滤连接异常的
                    if (dataSource.getLinkState() == 0 || dataSource.getUseState() == 0) {
                        iterator.remove();
                    }
                }
            }
        }
    }

    @Override
    public List<DataSource> modelCenterSpecificDataSourceByUser(DataSourceQueryDTO dto) {
        Assert.notBlank(dto.getType().name(), "数据源类型为空!!!");
        SysUser user = LoginHelper.getLoginUser();
        List<Long> userWorkGroupIds = workGroupUserService.getUserWorkGroupIds(user.getId());
        List<DataSource> dataSourceList;
        //只查询启用的数据库
        dto.setUseState(1);
        if (DataSourceTypeEnum.JDBC.equals(dto.getType())) {
            dataSourceList = dataSourceDAO.listJDBCDataSourceByUser(user, dto.getType().name(), dto, userWorkGroupIds);
        } else {
            dataSourceList = dataSourceDAO.listSpecificDataSourceByUser(user, dto.getType().name(), dto, userWorkGroupIds);
        }

        dataSourceList = CommonUtil.datasourceCreaterCheck(user, dataSourceList);
        if (DataSourceTypeEnum.FILE.equals(dto.getType()) || DataSourceTypeEnum.DIR.equals(dto.getType())) {
            if (DataSourceTypeEnum.FILE.equals(dto.getType())) {
                //建模中心文件数据源显示指定文件类型
                List<SysDictItem> sysDictItemList = dataSourceDAO.getSysDictItemByCode("datasource_file_filter_type");
                Set<String> fileTypeSet = sysDictItemList.stream().filter(Objects::nonNull).map(SysDictItem::getItemValue).collect(Collectors.toSet());
                dataSourceList = dataSourceList.stream().filter(Objects::nonNull).filter(dataSource -> fileTypeSet.contains(dataSource.getSubType()))
                        .collect(Collectors.toList());
            }
        } else if (DataSourceTypeEnum.JDBC.equals(dto.getType())) {
            //filterDataSource(dataSourceList);
        }

        if (dto.getFileAndDirUnionQuery() != null && dto.getFileAndDirUnionQuery() == 1) {
            dataSourceList.addAll(dataSourceDAO.listSpecificDataSourceByUser(user, DataSourceTypeEnum.DIR.name(), dto, userWorkGroupIds));
        }

        return dataSourceList;
    }

    @Override
    public Map<DataSourceTypeEnum, Integer> groupCount() {
        SysUser user = LoginHelper.getLoginUser();
        //List<DataSource> list = dataSourceDAO.listPartDataSourceByUser(user, new DataSourceQueryDTO());
        LambdaQueryWrapper<DataSource> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DataSource::getTenantId, user.getTenantId());
        List<DataSource> list = dataSourceDAO.selectList(queryWrapper);
        return list.stream().collect(Collectors.groupingBy(DataSource::getType)).entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, x -> x.getValue().size(), (val, next) -> val));
    }

    @Override
    public DataSourceTreeVO getBindMeteDataSourceTree(SysUser user, boolean readTable) {
        DataSourceTreeVO groupingDataSourceTree = getGroupingDataSourceTree(user, true, readTable);
        //数据库数据源只显示 mysql tdengine
        List<JSONObject> jdbcDataSource = groupingDataSourceTree.getJdbcDataSource();
        if (CollUtil.isNotEmpty(jdbcDataSource)) {
            Iterator<JSONObject> iterator = jdbcDataSource.iterator();
            while (iterator.hasNext()) {
                JSONObject next = iterator.next();
                String subType = next.getString("subType");
                if (!StrUtil.equalsIgnoreCase("mysql", subType) && !StrUtil.startWithIgnoreCase(subType, "tdengine")) {
                    iterator.remove();
                }
            }
        }
        return groupingDataSourceTree;
    }

    @Override
    public DataSourceTreeVO getDataSetDBTree(SysUser user, boolean readTable) {
        return getGroupingDataSourceTree(user, false, readTable);
    }


//    @Override
//    public void testConnection() {
//        List<DataSource> sources = list(new LambdaQueryWrapper<DataSource>()
//                //这里只测试JDBC类型的数据源的连接状态
//                .eq(true, DataSource::getType, DataSourceTypeEnum.JDBC.name()));
////                .eq(true, DataSource::getOpened, OpenedEnum.opened.code));
//        sources.parallelStream().forEach(s -> {
//            try {
//                DataProviderSource dataProviderSource = dataProviderService.parseDataProviderConfig(s);
//                Object connection = dataProviderService.testConnection(dataProviderSource);
//                if (Objects.nonNull(connection) || StringUtils.equals("true", connection.toString())) {
//                    s.setLinkState(RunningStatusEnum.normal.code);
//                    log.info("------------->数据源心跳检测成功------->");
//                } else {
//                    s.setLinkState(RunningStatusEnum.wrong.code);
//                    log.info("------------->数据集心跳检测失败------->");
//                }
//            } catch (Exception e) {
//                s.setLinkState(RunningStatusEnum.wrong.code);
//                log.error("-------------数据源心跳检测失败,原因是： " + e.getMessage() + "------------->");
//            }
//
//        });
//        dataSourceDAO.batchUpdateLinkStateById(sources);
//    }
//
//    @Override
//    public DataProviderConfigTemplate getSourceConfigTemplate(String type) {
//        return null;
//    }
//
//    @Override
//    public boolean checkUnique(String sourceId, String parentId, String name) {
//        return false;
//    }
//
//    @Override
//    public DataSource createSource(DataSourceParamDTO dataSourceParamDTO) {
//        return null;
//    }
//
//    @Override
//    public DataSource updateSource(DataSourceParamDTO dataSourceParamDTO) {
//        return null;
//    }
//
//    @Override
//    public SchemaInfo getSourceSchemaInfo(String sourceId) {
//        return null;
//    }
//
//    @Override
//    public void syncSourceSchema(String sourceId) {
//
//    }
//
//    @Override
//    public void active(DataSource dataSource, Integer status) {
//
//    }
//
//    @Override
//    public void checkAliasName(String config) {
//
//    }

    @Override
    public Connection getConnectionById(Long datasourceId) {
        DataSource dataSource = getById(datasourceId);
        if (dataSource == null) {
            throw new BusinessException("获取连接异常：数据源不存在");
        }
        return getConnection(dataSource);
    }

    @Override
    public Connection getConnection(DataSource dataSource) {
        if (StrUtil.isBlank(dataSource.getConfig())) {
            throw new BusinessException("获取连接异常：连接配置信息为空");
        }
        JSONObject config = JSONObject.parseObject(dataSource.getConfig());
        String url = config.getString("url");
        if (DBUrlUtil.checkUrl(url)) {
            List<String> urls = DBUrlUtil.handleUrl(url);
            Random random = new Random();
            int i = random.nextInt(urls.size());
            url = (String) urls.get(i);
        }
        String driverClass = config.getString("driverClass");
        String user = config.getString("user");
        String password = config.getString("password");
        try {
            Class.forName(driverClass);
            return DriverManager.getConnection(url, user, RSAUtils.decode(password, privateKey));
        } catch (Exception e) {
            throw new BusinessException("获取数据源连接失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, AutoCloseable> getDataByCondition(Long datasourceId, String tableName, List<Map<String, String>> condition) {
        try {
            Connection connection = getConnectionById(datasourceId);
            Statement statement = connection.createStatement();
            StringBuilder sb = new StringBuilder();
            sb.append("SELECT * FROM `").append(tableName).append("`");
            if (condition != null && condition.size() > 0) {
                sb.append(" WHERE ");
                for (int i = 0; i < condition.size(); i++) {
                    Map<String, String> conditionItem = condition.get(i);
                    if (i != 0) {
                        sb.append(" AND ");
                    }
                    switch (conditionItem.get("conditionType")) {
                        case "between":
                            sb.append(conditionItem.get("columnName"))
                                    .append(" BETWEEN ")
                                    .append("'").append(conditionItem.get("value1")).append("'")
                                    .append(" AND ")
                                    .append("'").append(conditionItem.get("value2")).append("'");
                            break;
                        case "gt":
                            sb.append(conditionItem.get("columnName"))
                                    .append(" > ")
                                    .append("'").append(conditionItem.get("value1")).append("'");
                            break;
                        case "lt":
                            sb.append(conditionItem.get("columnName"))
                                    .append(" < ")
                                    .append("'").append(conditionItem.get("value1")).append("'");
                            break;
                        default:
                            break;
                    }
                }
            }
            ResultSet resultSet = statement.executeQuery(sb.toString());
            Map<String, AutoCloseable> map = new HashMap<>();
            // 将资源都返回给调用方来关闭
            map.put("connection", connection);
            map.put("statement", statement);
            map.put("resultSet", resultSet);
            return map;
        } catch (SQLException e) {
            throw new BusinessException(e.getMessage());
        }
    }

    @Override
    public DataSource enable(Long objId) {
        DataSource dataSource = getById(objId);
        if (Objects.isNull(dataSource)) return null;
        dataSource.setUseState(GlobalConstants.STATUS_1);
        updateById(dataSource);
        return dataSource;
    }

    @Override
    public DataSource disable(Long objId) {
        DataSource dataSource = getById(objId);
        if (Objects.isNull(dataSource)) return null;
        dataSource.setUseState(GlobalConstants.STATUS_0);
        updateById(dataSource);
        return dataSource;
    }

    @Override
    public List<DataSource> listDataSource(DataSourceQueryDTO dto) {
        SysUser user = LoginHelper.getLoginUser();
        List<Long> userWorkGroupIds = workGroupUserService.getUserWorkGroupIds(user.getId());
        PageUtil.configPageHelper(dto.getPage(), dto.getSize(), dto.getOrderBy(), DefaultSortEnum.CREATE_TIME_DESC.sort);
        return CommonUtil.datasourceCreaterCheck(user, dataSourceDAO.listPartDataSourceByUser(user, dto, userWorkGroupIds));
    }

    /**
     * @desc: 数据源数据查询
     * @author: wx
     * @date: 2023/9/12 19:43
     * @param: dto
     * @return:
     */
    @Override
    public DataSourceDataVO getDataSourceData(DataSourceDataQueryDTO dto) {
        DataSource dataSource = getById(dto.getId());
        if (dataSource == null) {
            throw new BusinessException("数据源不存在: " + dto.getId());
        }
        IDataSourceHandler handler = handlers.get(dataSource.getType());
        if (handler == null) {
            throw new BusinessException("不支持的数据源（" + dto.getId() + "）类型（" + dataSource.getType().name() + "）");
        }

        long count = handler.count(dataSource, dto);
        List<List<Object>> list;
        if (count > 0) {
            list = handler.list(dataSource, dto);
        } else {
            list = Collections.emptyList();
        }

        DataSourceDataVO vo = new DataSourceDataVO();
        vo.setData(PageExUtil.transPageInfo(dto.getPage().intValue(), dto.getSize(), count, list));
        List<ColumnVO> title = handler.title(dataSource, dto.getTable());
        vo.setColumns(title.stream().map(ColumnVO::getName).collect(Collectors.toList()));
        return vo;
    }

    /**
     * 构造数据源结构树
     *
     * @param user
     * @param requireApi
     * @return
     */
    private DataSourceTreeVO getGroupingDataSourceTree(SysUser user, boolean requireApi, boolean readTable) {
        List<Long> userWorkGroupIds = workGroupUserService.getUserWorkGroupIds(user.getId());
        //树结构现在只需要 数据库、API、文件和目录导入形成的测点数据表
        List<DataSource> list = dataSourceDAO.listDataSourceByUser(user, new DataSourceQueryDTO(), userWorkGroupIds)
                .stream().filter(dataSource -> dataSource.getUseState() != null && dataSource.getUseState() == 1).filter(x -> !DataSourceTypeEnum.isStreamType(x.getType())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        //过滤没写入数据库的数据源
        Iterator<DataSource> dataSourceIterator = list.iterator();
        while (dataSourceIterator.hasNext()) {
            DataSource dataSource = dataSourceIterator.next();
            if (DataSourceTypeEnum.FILE.equals(dataSource.getType()) || DataSourceTypeEnum.DIR.equals(dataSource.getType())) {
                JSONObject configJSONObject = JSONObject.parseObject(dataSource.getConfig());
                if (configJSONObject == null || StrUtil.isBlank(configJSONObject.getString("clusterTableName"))) {
                    dataSourceIterator.remove();
                }
            }
        }

        Map<DataSourceTypeEnum, List<DataSource>> grouping = list.stream()
                .collect(Collectors.groupingBy(DataSource::getType));
        DataSourceTreeVO vo = new DataSourceTreeVO();
        vo.setJdbcDataSource(buildJdbcTree(new ArrayList<>(), grouping.getOrDefault(DataSourceTypeEnum.JDBC, Collections.EMPTY_LIST), readTable));
        List<DataSource> meteTableSources = new ArrayList<>();
        meteTableSources.addAll(grouping.getOrDefault(DataSourceTypeEnum.FILE, Collections.EMPTY_LIST));
        meteTableSources.addAll(grouping.getOrDefault(DataSourceTypeEnum.DIR, Collections.EMPTY_LIST));
        vo.setMeteTables(buildMeteTableTree(new ArrayList<>(), meteTableSources));
        if (requireApi) {
            vo.setApiDataSource(buildApiTree(new ArrayList<>(), grouping.getOrDefault(DataSourceTypeEnum.API, Collections.EMPTY_LIST)));
        }
        return vo;
    }

    //数据库结构树
    private List<JSONObject> buildJdbcTree(List<JSONObject> list, List<DataSource> sources, boolean readTable) {
        SysUser user = LoginHelper.getLoginUser();
        CommonUtil.checkUser(user);
        if (CollectionUtils.isEmpty(sources)) {
            return list;
        }
        sources.parallelStream().forEach(source -> {
            JSONObject js = new JSONObject();
            js.put(TREE_SOURCE_ID, source.getId());
            js.put(TREE_NAME, source.getName());
            js.put("subType", source.getSubType());
            js.put(FIELD_CREATE_TIME, source.getCreateTime());

            if (StrUtil.equalsIgnoreCase(source.getSubType(), "presto")) {
                JSONArray databaseArray = readPrestoDatabase(source, readTable, user);
                js.put(TREE_DATABASE_LIST, databaseArray);
                list.add(js);
            } else {
                JSONArray databaseArray = new JSONArray();
                try {
                    dataProviderService.passwordHandle(source);
                    DataProviderSource dataProviderSource = dataProviderService.parseDataProviderConfig(source);
                    Set<String> databases = dataProviderManager.readAllDatabases(dataProviderSource);
                    databases.parallelStream().forEach(d -> {
                        JSONObject database = new JSONObject();
                        database.put(TREE_DATABASE, d);
                        //查询到表信息
                        if (readTable) {
                            try {
                                //表权限过滤
                                database.put(TREE_TABLE_LIST, dataProviderService.readTablesFilter(d, source, user));
                            } catch (SQLException e) {
                                log.error("读取数据库失败!!! dataSource: {}, config: {}, database: {}", source.getId(), source.getConfig(), d, e);
                            }
                        }
                        databaseArray.add(database);
                    });
                } catch (Exception e) {
                    log.error("读取数据源失败!!! dataSource: {}, config: {}", source.getId(), source.getConfig(), e);
                }
                js.put(TREE_DATABASE_LIST, databaseArray);
                list.add(js);
            }
        });
        //返回结果排序
        list.sort(DATASOURCE_TREE_COMPARATOR);
        return list;
    }


    private JSONArray readPrestoDatabase(DataSource source, boolean readTable, SysUser user) {
        JSONArray databaseArr = new JSONArray();
        String database = "";
        try {
            dataProviderService.passwordHandle(source);
            String catalogName = JSONObject.parseObject(source.getConfig()).getString("catalogName");
            TestExecuteParamDTO testExecuteParamDTO = new TestExecuteParamDTO();
            testExecuteParamDTO.setSourceId(source.getId().toString());
            testExecuteParamDTO.setCatalogName(catalogName);
            Set<String> databaseSet = dataProviderService.readAllDatabases(testExecuteParamDTO);
            source.setCatalog(catalogName);
            for (String databaseName : databaseSet) {
                JSONObject databaseObj = new JSONObject();
                database = databaseName;
                databaseObj.put(TREE_DATABASE, databaseName);
                if (readTable) {
                    //表权限过滤
                    databaseObj.put(TREE_TABLE_LIST, dataProviderService.readTablesFilter(databaseName, source, user));
                }
                databaseArr.add(databaseObj);
            }
        } catch (Exception e) {
            log.error("读取数据库失败!!! dataSource: {}, config: {}, database: {}", source.getId(), source.getConfig(), database, e);
        }
        return databaseArr;
    }


    private List<JSONObject> buildApiTree(List<JSONObject> list, List<DataSource> sources) {
        if (CollectionUtils.isEmpty(sources)) return list;
        sources.forEach(source -> {
            JSONObject js = new JSONObject();
            js.put(TREE_SOURCE_ID, source.getId());
            js.put(TREE_NAME, source.getName());
            js.put(FIELD_CREATE_TIME, source.getCreateTime());
            list.add(js);
        });
        list.sort(DATASOURCE_TREE_COMPARATOR);
        return list;
    }


    //测点数据表结构树
    private List<JSONObject> buildMeteTableTree(List<JSONObject> list, List<DataSource> sources) {
        if (CollectionUtils.isEmpty(sources)) return list;
        sources.forEach(source -> {
            try {
                JSONObject config = JSONObject.parseObject(source.getConfig());
                String localTableName = (String) config.getOrDefault(TREE_TABLE_LOCAL, "");
                String clusterTableName = (String) config.getOrDefault(TREE_TABLE_CLUSTER, "");
                Integer merge = (Integer) config.getOrDefault(DIR_MERGE, 0);
                if ((DataSourceTypeEnum.isDirType(source.getType()) && Objects.equals(merge, 1)) || StringUtils.isNotBlank(localTableName)) {
                    JSONObject js = new JSONObject();
                    js.put(TREE_SOURCE_ID, source.getId());
                    js.put(TREE_NAME, source.getName());
                    js.put(TREE_TABLE_LOCAL, localTableName);
                    js.put(TREE_TABLE_CLUSTER, clusterTableName);
                    js.put(FIELD_CREATE_TIME, source.getCreateTime());
                    list.add(js);
                }
            } catch (Exception e) {
                log.error("数据源配置解析异常！！! dataSource: {},config: {}", source.getId(), source.getConfig());
            }
        });
        list.sort(DATASOURCE_TREE_COMPARATOR);
        return list;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        Map<String, IDataSourceHandler> handlerMap = applicationContext.getBeansOfType(IDataSourceHandler.class);
        handlerMap.forEach((k, v) -> handlers.put(v.support(), v));
    }
}
