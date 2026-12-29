package com.ikas.ai.server.module.data.service.ploy;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.common.dataprovider.enums.ScriptType;
import com.ikas.ai.common.dataprovider.enums.ValueType;
import com.ikas.ai.common.dataprovider.model.*;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.common.utils.RSAUtils;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.data.constants.DataSetConstants;
import com.ikas.ai.server.module.data.entity.DatasourceConfig;
import com.ikas.ai.server.module.data.enums.CHDataTypeEnum;
import com.ikas.ai.server.module.data.enums.DataSourceTypeEnum;
import com.ikas.ai.server.module.data.service.DataSetService;
import com.ikas.ai.server.module.dataprovider.service.impl.JdbcDataProviderService;
import com.ikas.ai.server.module.dataprovider.service.impl.ProviderManagerService;
import com.ikas.ai.server.module.flow.enums.HandleType;
import com.ikas.ai.server.module.flow.model.ReSaveParam;
import com.ikas.ai.task.Task;
import com.ikas.ai.task.TaskHelper;
import com.ikas.ai.utils.AppContextUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

@Component
@SuppressWarnings("all")
public class OtherDataSourcePloy implements DsPloy {

    private final Integer PAGE_SIZE = 10000;

    private static final String SQL_COLUMN_FIRST = "SELECT * FROM %s limit 1";

    private static final String SQL_COUNT = "select count(1) as total from %s";

    //私钥
    @Value("${rsa.private.key}")
    private String privateKey;
    @Resource
    private ProviderManagerService providerManagerService;

    @Override
    public DataSourceTypeEnum key() {
        return DataSourceTypeEnum.OTHER_DATASOURCE;
    }

    @Override
    public Boolean test(DatasourceConfig config) {
        Long dataSetId = config.getDataSetId();
        try {
            Dataframe dataframe = parseDataSource(dataSetId, 1, 10, true);
            if(dataframe != null && dataframe.getColumns().size() > 0){
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public String url(DatasourceConfig config) {
        return null;
    }

    @Override
    public List<String> columns(DatasourceConfig config) {
        Long dataSetId = config.getDataSetId();
        try {
            Dataframe dataframe = parseDataSource(dataSetId, 1, 10, false);
            List<String> columns = StringUtil.rename(dataframe.getColumns().stream().map(Column::columnName).collect(Collectors.toList()));
            if(!columns.contains(DataSetConstants.ID) && !columns.contains(DataSetConstants.ID.toUpperCase())){
                columns.add(0, DataSetConstants.ID);
            }
            return columns;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public LinkedHashMap<String, CHDataTypeEnum> columnsType(DatasourceConfig config) {
        LinkedHashMap<String, CHDataTypeEnum> types = Maps.newLinkedHashMap();
        Long dataSetId = config.getDataSetId();
        try {
            Dataframe dataframe = parseDataSource(dataSetId, 1, 10, false);
            List<Column> columns = dataframe.getColumns();
            List<String> list = columns.stream().map(Column::columnName).collect(Collectors.toList());
            if(!list.contains(DataSetConstants.ID)){
                types.put(DataSetConstants.ID, CHDataTypeEnum.Int32);
            }
            columns.stream().forEach(item -> {
                String[] name = item.getName();
                ValueType type = item.getType();
                types.put(name.length == 1 ? name[0] : name[1], CHDataTypeEnum.valueOf(matcherColumnType(type)));
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
        return types;
    }

    @Override
    public LinkedHashMap<String, Boolean> columnNullable(DatasourceConfig config) {
        LinkedHashMap<String, Boolean> nullableMap = Maps.newLinkedHashMap();
        Long dataSetId = config.getDataSetId();
        try {
            Dataframe dataframe = parseDataSource(dataSetId, 1, 10, false);
            List<Column> columns = dataframe.getColumns();
            List<String> list = columns.stream().map(Column::columnName).collect(Collectors.toList());
            if(!list.contains(DataSetConstants.ID)){
                nullableMap.put(DataSetConstants.ID, false);
            }
            columns.stream().forEach(item -> {
                String[] name = item.getName();
                ValueType type = item.getType();
                nullableMap.put(name.length == 1 ? name[0] : name[1], isNullable(type));
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
        return nullableMap;
    }

    //字段类型转换
    private String matcherColumnType(ValueType columnName) {
        String cloumnType = "";
        switch (columnName){
            case NUMERIC:
                cloumnType = CHDataTypeEnum.Float64.name();
                break;
            case DATE:
                cloumnType = CHDataTypeEnum.DateTime.name();
                break;
            case BOOLEAN:
                cloumnType = CHDataTypeEnum.Bool.name();
                break;
            case STRING:
                cloumnType = CHDataTypeEnum.String.name();
                break;
            default:
                cloumnType = CHDataTypeEnum.String.name();
                break;
        }
        return cloumnType;
    }

    private boolean isNullable(ValueType columnName) {
        return false;
    }

    //多数据源适配处理数据，不同于本地数据源，这个需要解析配置获取Connection，然后获取数据
    @Override
    public void parallelCopy(ReSaveParam reSaveParam, DatasourceConfig config, BiPredicate<JSONArray, Long> ifToNext, BiConsumer<DatasourceConfig, Long> done) {
        AtomicLong atomicLong = new AtomicLong(1);
        Long dataSetId = config.getDataSetId();
        try {
            Dataframe dataframe = parseDataSource(dataSetId, 1, 10, true);
            // 获取当前表数据总和
            Long total = dataframe.getPageInfo().getTotal();
            if (total.intValue() <= 0) {
                throw new BusinessException("数据源中无数据");
            }
            long index = 1;
            Long pageTotal = (total / PAGE_SIZE) + (total % PAGE_SIZE == 0 ? 0 : 1);

            for (; index <= pageTotal; index++) {
                Dataframe dataframe1 = parseDataSource(dataSetId, index, PAGE_SIZE, false);
                Task task = () -> {
                    writeTask(reSaveParam, dataframe1, atomicLong, ifToNext);
                };
                AppContextUtil.getBean(TaskHelper.class).doTask(task);
            }
            Optional.ofNullable(done).ifPresent(d -> d.accept(config, total));
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException("拷贝数据异常，" + e.getMessage());
        }
    }


    public void writeTask(ReSaveParam reSaveParam, Dataframe dataframe, AtomicLong atomicLong, BiPredicate<JSONArray, Long> ifToNext) {
        try {
            List<Column> columns = dataframe.getColumns();
            List<String> list = columns.stream().map(item -> {
                String[] name = item.getName();
                return name.length == 1 ? name[0] : name[1];
            }).collect(Collectors.toList());
            List<List<Object>> rows = dataframe.getRows();
            List<JSONObject> dataList = rows.stream().map(item -> {
                JSONObject jsonObject = new JSONObject(true);
                for (int i = 0; i < item.size(); i++) {
                    jsonObject.put(list.get(i), item.get(i));
                }
                return jsonObject;
            }).collect(Collectors.toList());

            dataList = handleData(reSaveParam, dataList);
            dataList.stream().forEach(p -> {
                p.put(DataSetConstants.ID, atomicLong.getAndIncrement());
            });
            ifToNext.test(new JSONArray((List)dataList), atomicLong.get() - 1);
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    //解析数据库配置信息
    private Dataframe parseDataSource(Long dataSetId, long pageNum, long pageSize, boolean countTotal) throws Exception{
        DataSetService dataSetService = AppContextUtil.getBean(DataSetService.class);
        JSONObject jsonObject = dataSetService.selectDataSource(dataSetId);
        if(jsonObject == null || jsonObject.isEmpty()){
            throw new BusinessException("查无信息");
        }
        DataProviderSource dataProviderSource = jsonObject.toJavaObject(DataProviderSource.class);
        dataProviderSource.setSourceId("Q" + dataSetId);
        String sql = jsonObject.getString("query_sql");

        JSONObject config = jsonObject.getJSONObject("config");
        Map<String, Object> properties = config.toJavaObject(Map.class);
        if (!CollectionUtils.isEmpty(properties)) {
            for (String key : properties.keySet()) {
                Object val = properties.get(key);
                if (key.equals(JdbcDataProviderService.PASSWORD)) {
                    properties.put(key, decryptValue(val.toString()));
                }
            }
        }
        dataProviderSource.setProperties(properties);

        QueryScript queryScript = QueryScript.builder()
                .test(true)
                .sourceId(dataSetId)
                .script(sql)
                .scriptType(ScriptType.SQL)
                .variables(new ArrayList<>())
                .schema(null)
                .build();
        PageInfo pageInfo = PageInfo.builder().pageNum(pageNum).pageSize(pageSize).countTotal(countTotal).build();
        ExecuteParam queryParam = ExecuteParam.builder().concurrencyOptimize(true).pageInfo(pageInfo).build();
        Dataframe dataframe = providerManagerService.executeOnSource(dataProviderSource, queryScript, queryParam);
        return dataframe;
    }


    /**
     * 对加密字符串进行解密操作
     * @param str
     * @return
     */
    public String decryptValue(String str){
        String decode = RSAUtils.decode(str, privateKey);
        return decode;
    }
}
