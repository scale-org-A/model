package com.ikas.ai.resourcecenter.utils;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.DataSetSaveDTO;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.FieldConfig;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.JoinSetting;
import com.ikas.ai.resourcecenter.module.dataset.model.vo.DataSetVO;
import com.ikas.dataprovider.script.JoinCondition;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/6 17:18
 * @version: V1.0
 */
public class DataSetUtil {
    //主数据源
    public static final String MAIN_DATA_SOURCE = "mainDataSource";
    //主数据库
    public static final String MAIN_DATABASE = "mainDatabase";
    public static final String MAIN_TABLE = "mainTable";
    public static final String JOIN_SETTINGS = "joinSettings";
    public static final String FIELD_CONFIGS = "fieldConfigs";

    public static final String LEFT_DATA_SOURCE = "leftDataSource";
    public static final String RIGHT_DATA_SOURCE = "rightDataSource";

    public static final String LEFT_TABLE_DATABASE = "leftDatabase";
    public static final String RIGHT_TABLE_DATABASE = "rightDatabase";

    public static final String JOIN_CONDITIONS = "joinConditions";
    public static final String JOIN_TYPE = "joinType";

    public static final String CONFIG_DATA_SOURCE = "dataSource";
    public static final String CONFIG_DATABASE = "database";
    public static final String CONFIG_FIELD = "field";
    public static final String CONFIG_TABLE = "table";
    public static final String CONFIG_ALIAS = "alias";
    public static final String CONFIG_OPERATOR = "operator";
    public static final String CONFIG_VALUE = "value";
    public static final String CONFIG_VALUE_TYPE = "valueType";


    /**
     * 数据库类型 数据集 dto解析为json串
     *
     * @param dto
     * @return
     */
    public static String getSettingJson(DataSetSaveDTO dto) {
        //选用的高级配置 不进行基本设置的解析
        if (StringUtils.isNotBlank(dto.getSuperiorSetting())) {
            return null;
        }
        JSONObject js = new JSONObject();
        js.set(MAIN_DATA_SOURCE, dto.getMainDataSource());
        js.set(MAIN_DATABASE, dto.getMainDatabase());
        js.set(MAIN_TABLE, dto.getMainTable());
        js.set(JOIN_SETTINGS, getJoinSettingsJson(dto.getJoinSettings()));
        js.set(FIELD_CONFIGS, getFieldConfigsJson(dto.getFieldConfigs()));

        return js.toJSONString(0);
    }

    /**
     * 配置json串解析为 VO
     *
     * @param setting
     * @param vo
     */
    public static void parstSetting(String setting, DataSetVO vo) {
        if (StringUtils.isBlank(setting)) return;
        try {
            JSONObject obj = new JSONObject(setting);
            String mainTable = obj.getStr(MAIN_TABLE);
            vo.setMainDatabase(obj.getStr(MAIN_DATABASE, ""));
            vo.setMainDataSource(obj.getStr(MAIN_DATA_SOURCE, ""));
            vo.setMainTable(mainTable);
            vo.setJoinSettings(getJoinSettingsList(obj.getJSONArray(JOIN_SETTINGS)));
            vo.setFieldConfigs(getFieldConfigsList(obj.getJSONArray(FIELD_CONFIGS)));

        } catch (Exception e) {
            throw new BusinessException("数据集配置异常,读取数据库数据集配置失败!!! DataSet: " + vo.getId());
        }

    }

    public static JSONArray getJoinSettingsJson(List<JoinSetting> settings) {
        JSONArray array = new JSONArray();
        if (!CollectionUtils.isEmpty(settings)) {
            settings.forEach(s -> {
                JSONObject obj = new JSONObject();
                obj.set(LEFT_DATA_SOURCE, s.getLeftDataSource());
                obj.set(RIGHT_DATA_SOURCE, s.getRightDataSource());
                obj.set(LEFT_TABLE_DATABASE, s.getLeftDatabase());
                obj.set(RIGHT_TABLE_DATABASE, s.getRightDatabase());
                //序列化连接字段
                obj.set(JOIN_CONDITIONS, JSONUtil.toJsonStr(s.getJoinConditions()));
//                obj.set(LEFT_TABLE, s.getLeftTable());
//                obj.set(RIGHT_TABLE, s.getRightTable());
                obj.set(JOIN_TYPE, s.getJoinType());
                array.add(obj);
            });
        }
        return array;
    }

    public static JSONArray getFieldConfigsJson(List<FieldConfig> configs) {
        JSONArray array = new JSONArray();
        if (!CollectionUtils.isEmpty(configs)) {
            configs.forEach(c -> {
                JSONObject obj = new JSONObject();
                obj.set(CONFIG_DATA_SOURCE, c.getDataSource());
                obj.set(CONFIG_DATABASE, c.getDatabase());
                obj.set(CONFIG_TABLE, c.getTable());
                obj.set(CONFIG_FIELD, c.getField());
                obj.set(CONFIG_ALIAS, c.getAlias());
                obj.set(CONFIG_OPERATOR, c.getOperator());
                obj.set(CONFIG_VALUE, c.getValue());
                obj.set(CONFIG_VALUE_TYPE, c.getValueType());
                array.add(obj);
            });
        }
        return array;
    }

    public static List<JoinSetting> getJoinSettingsList(JSONArray array) {
        return array.toList(JSONObject.class).stream().map(obj -> {
            JoinSetting setting = new JoinSetting();
            setting.setLeftDataSource(obj.getStr(LEFT_DATA_SOURCE, ""));
            setting.setRightDataSource(obj.getStr(RIGHT_DATA_SOURCE, ""));
            setting.setLeftDatabase(obj.getStr(LEFT_TABLE_DATABASE, ""));
            setting.setRightDatabase(obj.getStr(RIGHT_TABLE_DATABASE, ""));
            //反序列化连接字段
            setting.setJoinConditions(getJoinConditionList(obj.getStr(JOIN_CONDITIONS)));
//            setting.setLeftTable(obj.getStr(LEFT_TABLE));
//            setting.setRightTable(obj.getStr(RIGHT_TABLE));
            setting.setJoinType(obj.getStr(JOIN_TYPE));
//            setting.setLeftField(obj.getStr(LEFT_FIELD));
//            setting.setRightField(obj.getStr(RIGHT_FIELD));
            return setting;
        }).collect(Collectors.toList());
    }

    private static List<JoinCondition> getJoinConditionList(String jc) {
        return JSONUtil.toList(jc, JoinCondition.class);
    }

    public static List<FieldConfig> getFieldConfigsList(JSONArray array) {
        return array.toList(JSONObject.class).stream().map(obj -> {
            FieldConfig config = new FieldConfig();
            config.setDataSource(obj.getStr(CONFIG_DATA_SOURCE, ""));
            config.setDatabase(obj.getStr(CONFIG_DATABASE, ""));
            config.setTable(obj.getStr(CONFIG_TABLE));
            config.setField(obj.getStr(CONFIG_FIELD));
            config.setAlias(obj.getStr(CONFIG_ALIAS));
            config.setOperator(obj.getStr(CONFIG_OPERATOR));
            config.setValue(obj.getObj(CONFIG_VALUE));
            config.setValueType((obj.getStr(CONFIG_VALUE_TYPE)));
            return config;
        }).collect(Collectors.toList());
    }

    public static void main(String[] args) {
//        JSONArray array = new JSONArray();
//        List<JoinSetting> settings = getJoinSettingsList(array);
        System.out.println(String.format("%0" + 10 + "d", 222));
    }
}
