package com.ikas.ai.resourcecenter.module.datasource.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Log;
import com.ikas.ai.common.model.dto.DbQueryDataDTO;
import com.ikas.ai.enums.LogTypeEnum;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.dao.DataSourceDAO;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.JdbcTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceParamDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TestExecuteParamDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.Driver;
import com.ikas.ai.resourcecenter.module.datasource.service.DBDataSourceService;
import com.ikas.ai.resourcecenter.module.datasource.service.DataProviderService;
import com.ikas.ai.resourcecenter.module.datasource.service.PermissionCheckService;
import com.ikas.dataprovider.enums.ScriptTypeEnum;
import com.ikas.dataprovider.model.Column;
import com.ikas.dataprovider.model.DataProviderSource;
import com.ikas.dataprovider.model.Dataframe;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.sql.SQLException;
import java.text.Collator;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

/**
 * @desc: 数据源管理接口
 * @author: tanrenchao
 * @date: 2023/6/29 11:25
 * @version: V1.0
 */
@RequestMapping("/datasource/jdbc")
@RestController
public class DBDataSourceController extends BaseController {
    @Resource
    private DBDataSourceService dbDataSourceService;
    @Resource
    private PermissionCheckService permissionCheckService;
    @Resource
    private DataProviderService dataProviderService;

    @Resource
    private DataSourceDAO dataSourceDAO;
    @Value("${rsa.public.key}")
    private String publicKey;
    //对应t_data_source中数据源的id
    @Value("${mete.generate.dataset.clickhouse.datasource.name:10000}")
    private Long clickhouseDatasourceId;

    private Collator instance = Collator.getInstance(Locale.CHINA);
    // 判定sql是否为多表关联的正则表达式
    private Pattern pattern = Pattern.compile(
            "\\b(inner|left|right|full|cross)?\\s*join\\b.*?\\bon\\b",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
    public static final Integer DATA_VIEW_TOTAL = 10000;

    /**
     * 数据源分页查询 ,注意： 使用post请求时， 需继承 PageInfo
     *
     * @param
     * @return
     */
    @ApiOperation("查询数据源分页")
    @GetMapping("/search")
    public JsonResult pageQuery(DataSourceQueryDTO dto) {
        dto.setType(DataSourceTypeEnum.JDBC);
        return JsonResult.ok(new PageInfo<>(dbDataSourceService.searchSources(dto)));
    }

    @ApiOperation("查询数据源列表")
    @GetMapping("/list")
    public JsonResult sources(DataSourceQueryDTO dto) {
        return JsonResult.ok(dbDataSourceService.listSources(dto));
    }

    @ApiOperation("查询数据源")
    @GetMapping("/{objId}")
    public JsonResult findDataSource(@PathVariable("objId") Long objId) {
        return JsonResult.ok(dbDataSourceService.findDataSource(objId));
    }

    @ApiOperation("保存数据源")
    @PutMapping
    @Log(title = "数据源管理", function = "新增数据源",  desc = "新增数据源", paramExpression = "#dto.name",logType = LogTypeEnum.INSERT)
    public JsonResult saveDataSource(@RequestBody DataSourceParamDTO dto) {
        return JsonResult.ok(dbDataSourceService.saveDataSource(dto));
    }

    @ApiOperation(("修改数据源"))
    @PostMapping("/{objId}")
    @Log(title = "数据源管理", function = "修改数据源",  desc = "修改数据源", paramExpression = "#dto.name",logType = LogTypeEnum.UPDATE)
    public JsonResult updateDataSource(@RequestBody DataSourceParamDTO dto, @PathVariable("objId") Long objId) {
        dto.setId(objId);
        return JsonResult.ok(dbDataSourceService.updateDataSource(dto));
    }

    @ApiOperation("删除数据源")
    @DeleteMapping("/{objId}")
    @Log(title = "数据源管理", function = "删除数据源",  desc = "删除数据源", serviceClass = DBDataSourceService.class, method = "getById", field = "name", paramExpression = "#objId",logType = LogTypeEnum.DELETE)
    public JsonResult deleteDataSource(@PathVariable("objId") Long objId) {
        return JsonResult.ok(dbDataSourceService.deleteDataSource(objId));
    }

    @ApiOperation("查询数据源授权以及关联测点")
    @GetMapping("/checkAuth/{objId}")
    public JsonResult checkAuth(@PathVariable("objId") Long objId, @RequestParam(required = false) String authType) {
        return JsonResult.ok(dbDataSourceService.checkAuth(objId, authType));
    }

    /**
     * 测试连接是否配置正确
     *
     * @param config
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "测试链接是否配置正确",
            notes = "参数properties新增了chooseFields, " +
                    "chooseFieldsPath两个参数,值用逗号隔开")
    @PostMapping(value = "/test")
    public JsonResult testConnection(@RequestBody DataProviderSource config) throws Exception {
        Object object = dataProviderService.testJDBCConnection(config);
        return JsonResult.ok(object);
    }


    @ApiOperation("获取数据源下所有catalog列表")
    @PostMapping("/{sourceId}/catalogs")
    public JsonResult listCatalogs(@PathVariable("sourceId") Long sourceId) throws SQLException {
        return JsonResult.ok(dataProviderService.readAllCatalogs(sourceId));
    }


    /**
     * 获取数据源下所有数据库列表
     *
     * @param sourceId
     * @return
     * @throws SQLException
     */
    @ApiOperation("获取数据源下所有数据库列表")
    @PostMapping(value = "/{sourceId}/databases")
    public JsonResult listDatabases(@PathVariable("sourceId") String sourceId, @RequestBody TestExecuteParamDTO dto) throws SQLException {
        //Boolean permission = permissionCheckService.checkPermission(Long.valueOf(sourceId), AuthTypeEnum.JDBC);
        //Assert.isTrue(permission, ()-> new BusinessException("您无权查看"));
        dto.setSourceId(sourceId);
        return JsonResult.ok(dataProviderService.readAllDatabases(dto));
    }

    /**
     * 获取数据库下所有schema
     *
     * @param sourceId
     * @return
     * @throws SQLException
     */
    @ApiOperation("获取数据库下所有schema")
    @PostMapping(value = "/{sourceId}/database/schemas")
    public JsonResult listSchemas(@PathVariable("sourceId") String sourceId,
                                  @RequestBody TestExecuteParamDTO dto) {
        checkBlank(dto.getDatabaseName(), "数据库名称不能为空!!!");
        dto.setSourceId(sourceId);
        Set<String> schemaSet = dataProviderService.readSchemas(dto);
        //表名首字母排序
        List<String> schemaList = new ArrayList<>(schemaSet);
        Collections.sort(schemaList, instance);
        return JsonResult.ok(schemaList);
    }


    /**
     * 获取数据库下所有表的列表
     *
     * @param sourceId
     * @return
     * @throws SQLException
     */
    @ApiOperation("获取数据库下所有表的列表")
    @PostMapping(value = "/{sourceId}/database/tables")
    public JsonResult listTables(@PathVariable("sourceId") String sourceId,
                                 @RequestBody TestExecuteParamDTO dto) throws SQLException {
        checkBlank(dto.getDatabaseName(), "数据库名称不能为空!!!");
        dto.setSourceId(sourceId);
        Set<String> tableSet = dataProviderService.readTables(dto);
        //表名首字母排序
        List<String> tableList = new ArrayList<>(tableSet);
        Collections.sort(tableList, instance);
        return JsonResult.ok(tableList);
    }

    /**
     * 获取表的所有字段列表
     *
     * @param sourceId
     * @return
     * @throws SQLException
     */
    @ApiOperation("获取表的所有字段列表")
    @PostMapping(value = "/{sourceId}/database/table/columns")
    public JsonResult getTableInfo(@PathVariable("sourceId") String sourceId,
                                   @RequestBody TestExecuteParamDTO dto) throws SQLException {
        checkBlank(dto.getDatabaseName(), "数据库名称不能为空!!!");
        checkBlank(dto.getTableName(), "数据表名称不能为空!!!");
        dto.setSourceId(sourceId);
        Set<Column> columns = dataProviderService.readTableColumns(dto);
        return JsonResult.ok(columns);
    }

    /**
     * 查询数据集内容
     * @param sourceId
     * @param param
     * @return
     * @throws Exception
     */
    @ApiOperation("查询表的数据")
    @PostMapping("/{sourceId}/database/table/data/query")
    public JsonResult queryData(@PathVariable("sourceId") Long sourceId,
                                @RequestBody TestExecuteParamDTO param) throws Exception {
        checkBlank(param.getDatabaseName(), "数据库名称不能为空!!!");
        //查询类型为STRUCT时,需要指定主表名称
        if (ScriptTypeEnum.STRUCT == param.getScriptTypeEnum()) {
            checkBlank(param.getTableName(), "数据表名称不能为空!!!");
        }
        if (!sourceId.equals(clickhouseDatasourceId)) {
            //检查是否有权限查看数据
            Boolean permission = permissionCheckService.checkPermission(sourceId, AuthTypeEnum.JDBC);
            Assert.isTrue(permission, ()-> new BusinessException("您无权查看"));
        }
        TestExecuteParamDTO dto = new TestExecuteParamDTO();
        dto.setDataTotal(DATA_VIEW_TOTAL);
        buildExecuteParamDTO(dto, param, sourceId, param.getDatabaseName(), param.getTableName());
        Dataframe dataframe = dataProviderService.testExecute(dto);
        List<Column> columns = dataframe.getColumns();
        List<List<Object>> rows = dataframe.getRows();
        if(CollUtil.isNotEmpty(columns)){
            // 处理 name 并去重，同时保留原有顺序
            Map<String, Column> uniqueColumns = new LinkedHashMap<>();
            for (int i = 0; i < columns.size(); i++) {
                Column item = columns.get(i);
                String[] itemName = item.getName();
                if(itemName.length > 1){
//                    itemName[1] = itemName[1].replace(itemName[0].concat("_"), "");
                    String key = itemName[1].replace(itemName[0].concat("_"), "");
                    if (!uniqueColumns.containsKey(key)) {
                        uniqueColumns.put(key, item);
                    } else {
                        final int num = i;
                        rows.parallelStream().forEach(objectList->{
                            objectList.remove(num);
                        });
                    }
                }
            }
            if(CollUtil.isNotEmpty(uniqueColumns)) {
                dataframe.setColumns(new ArrayList<>(uniqueColumns.values()));
            }
        }
        // 多表关联时需单独处理字段名为->表名_字段名
        dataframe.getColumns().forEach(column -> {
            if (column.getName().length > 1
                    && ObjectUtil.isNotEmpty(dto.getJoinColumns())
                    || (dto.getScript() != null && pattern.matcher(dto.getScript()).find())) {
                AtomicBoolean hasAlias = new AtomicBoolean(false);
                if (ObjectUtil.isNotEmpty(dto.getColumns())) {
                    dto.getColumns().forEach(item -> {
                        String[] columnNames = item.getColumnNames(false, "");
                        if (columnNames.length > 1
                                && columnNames[0].equals(column.getName()[0])
                                && ObjectUtil.isNotEmpty(item.getAlias())
                                && column.getName()[1].equals(item.getAlias())) {
                            hasAlias.set(true);
                        }
                    });
                }
                if (hasAlias.get()) {
                    column.setName(column.getName()[0], column.getName()[1]);
                } else {
                    column.setName(column.getName()[0], column.getName()[0] + "_" + column.getName()[1]);
                }
            }
        });
        return JsonResult.ok(dataframe);
    }

    /**
     * 根据sql语句查询数据
     *
     * @param sourceId
     * @param dbQueryDataDTO
     * @return
     * @throws Exception
     */
    @PostMapping("/{sourceId}/database/data/sql/query")
    public JsonResult queryData(@PathVariable("sourceId") Long sourceId,
                                @RequestBody DbQueryDataDTO dbQueryDataDTO) {
        return JsonResult.ok(dataProviderService.queryData(sourceId, dbQueryDataDTO));
    }

    @ApiOperation("查询数据库类型列表")
    @GetMapping("/type/list")
    public JsonResult queryDBTypeList() {
        return JsonResult.ok(JdbcTypeEnum.values());
    }

    /**
     * 获取数据库模板信息
     *
     * @param dbName
     * @return
     */
    @ApiOperation("查询数据库驱动")
    @GetMapping("/{dbType}/driver")
    public JsonResult findDriver(@PathVariable("dbType") String dbName) {
        Driver driver = dbDataSourceService.selectOne(dbName);
        return JsonResult.ok(driver);
    }

    @ApiOperation("获取RSA密钥")
    @GetMapping("/publicKey")
    public JsonResult getPublicKey() {
        return JsonResult.ok(publicKey);
    }

    //配置查询参数
    private void buildExecuteParamDTO(TestExecuteParamDTO dto, TestExecuteParamDTO param, Long sourceId, String databaseName, String tableName) {
        dto.setSourceId(String.valueOf(sourceId));
        if (!StrUtil.isBlank(param.getTableName())) {
            dto.setTableName(param.getTableName());
        }
        dto.setPageNum(param.getPage());
        dto.setPageSize(param.getSize());
        dto.setScriptTypeEnum(param.getScriptTypeEnum());
        dto.setCatalogName(param.getCatalogName());

        DataSource dataSource = dataSourceDAO.selectById(dto.getSourceId());
        if (StrUtil.equalsIgnoreCase(dataSource.getSubType(), "PRESTO")) {
            dto.setCatalogName(dataSource.getCatalog());
        }
        String script;
        if (ScriptTypeEnum.STRUCT == dto.getScriptTypeEnum()) {
            dto.setColumns(param.getColumns());
            dto.setFilters(param.getFilters());
            dto.setJoinColumns(param.getJoinColumns());
            //struct类型的脚本格式
            script = "{\"database\":[\"" + databaseName + "\"],\"table\":[\"" + tableName + "\"],\"columns\":\"all\",\"joins\":[],\"sourceId\":\"" + sourceId + "\"}";
            if (StringUtils.isNotBlank(dto.getCatalogName())) {
                script = String.format("{\"catalog\":[\"%s\"],", dto.getCatalogName()) + script.substring(1);
            }
        } else {
            //sql类型的查询
            script = param.getScript();
        }
//        script = "select * from t_data_source where type='JDBC';";
        dto.setScript(script);
        dto.setVariables(Collections.emptyList());
        dto.setTest(false);
    }
}
