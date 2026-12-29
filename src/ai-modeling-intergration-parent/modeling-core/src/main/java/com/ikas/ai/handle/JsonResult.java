package com.ikas.ai.handle;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import com.alibaba.fastjson.serializer.SerializeConfig;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.alibaba.fastjson.serializer.ValueFilter;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.enums.JsonResultType;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 返回给前台的json结果
 *
 * @author HXH
 */
public class JsonResult extends LinkedHashMap{

    public final static String TAGCODE = "code";
    public final static String TAGMSG = "msg";
    public final static String TAGDATA = "data";
    public final static String TAGURL = "url";
    public final static String REMARK = "remark";
    public static final String TRACE_ID = "traceId";

    /**
     * 处理空值
     */
    private final ValueFilter filter = (obj, s, v) -> v == null ? "" : v;
    /**
     * 结果类型
     */
    private JsonResultType type;
    /**
     * 异常信息
     */
    private String message = "";
    /**
     * 描述信息
     */
    private String remark = "";

    /**
     * 构造函数
     */
    public JsonResult() {
        this.type = JsonResultType.OK;
        this.put(TAGCODE, this.getType().getValue());
        this.put(TAGMSG, this.getMessage());
        this.put(REMARK, this.getRemark());
        this.put(TRACE_ID, MDC.get(TRACE_ID));
    }

    /**
     * 构造函数
     *
     * @param type 结果类型
     */
    public JsonResult(JsonResultType type) {
        this();
        this.setType(type);
    }

    public JsonResult(JsonResultType type, String message) {
        this(type);
        this.setMessage(message);
    }
    public <T> JsonResult(JsonResultType type, String message, T t) {
        this(type);
        this.add(t);
        this.setMessage(message);
    }

    /**
     * 正常返回的无参静态方法
     */
    public static JsonResult ok() {
        return new JsonResult(JsonResultType.OK, "操作成功");
    }

    /**
     * 正常返回的有值静态方法
     */
    public static <T> JsonResult ok(T result) {
        JsonResult json = ok();
        json.add(result);
        return json;
    }

    /**
     * 无参异常返回
     *
     * @return
     */
    public static JsonResult error() {
        return error(JsonResultType.ERROR);
    }

    public static <T> JsonResult error(T result) {
        JsonResult json = error();
        json.add(result);
        return json;
    }

    /**
     * 带参异常返回
     * @param type
     * @return
     */
    public static JsonResult error(JsonResultType type) {
        return error(type, "系统错误");
    }

    /**
     * 异常返回错误信息
     *
     * @return
     */
    public static JsonResult error(String message) {
        return error(JsonResultType.ERROR, message);
    }

    /**
     * 带参异常返回
     * @param type
     * @return
     */
    public static JsonResult error(JsonResultType type, String message) {
        JsonResult jsonResult = new JsonResult(type, message);
        jsonResult.setRemark(message);
        return jsonResult;
    }


    /**
     * 正常返回的无参静态方法
     */
    public static String success() {
        JsonResult json = ok();
        return json.toJSON();
    }

    /**
     * 正常返回的有值静态方法
     * @param result 返回对象
     */
    public static <T> String success(T result) {
        JsonResult json = ok();
        json.add(result);
        return json.toJSON();
    }
    /**
     * 正常返回的有值静态方法
     * @param message 返回信息
     */
    public static String success(String message) {
        JsonResult json = ok();
        json.setMessage(message);
        return json.toJSON();
    }

    /**
     * 失败返回的无参静态方法
     */
    public static String fail() {
        JsonResult json = error();
        return json.toJSON();
    }
    /**
     * 失败返回的无参静态方法
     */
    public static String fail(String msg) {
        JsonResult json = error(msg);
        return json.toJSON();
    }

    /**
     * 带参异常返回
     * @param type
     * @return
     */
    public static String fail(JsonResultType type, String message) {
        return error(type, message).toJSON();
    }

    /**
     * 增加传出的结果
     *
     * @param key
     * @param value
     * @return
     */
    public JsonResult add(String key, Object value) {
        if (this.containsKey(key)) {
            this.remove(key);
        }
        boolean bsuccess = false;
        if (value instanceof String) {
            String tmp = value.toString();
            if (isJsonObject(tmp)) {
                JSONObject obj = JSON.parseObject(tmp, Feature.OrderedField);
                this.put(key, obj);
                bsuccess = true;
            } else if (isJsonArray(tmp)) {
                JSONArray obj = JSON.parseArray(tmp);
                this.put(key, obj);
                bsuccess = true;
            }
        }
        if (!bsuccess) {
            this.put(key, value);
        }
        return this;
    }

    /**
     * 增加集合到集合中
     *
     * @param data
     * @param total
     * @return
     */
    public JsonResult add(List<?> data, int total) {
        this.add(TAGDATA, data);
        this.add("iTotalRecords", total);
        this.add("iTotalDisplayRecords", total);
        return this;
    }

    /**
     * 增加单个数据对象到集合中
     *
     * @param data
     * @return
     */
    public JsonResult add(Object data) {
        this.add(TAGDATA, data);
        return this;
    }

    /**
     * 移除传出的结果
     *
     * @param key
     * @return
     */
    public JsonResult remove(String key) {
        this.remove(key);
        return this;
    }

    /**
     * 输出JSON字符串
     *
     * @return
     */
    public String toJSON() {
        return JSONObject.toJSONString(toJsonObject(), JsonSerializeHandler.instance(), filter, SerializerFeature.WriteNullStringAsEmpty, SerializerFeature.WriteNullListAsEmpty, SerializerFeature.SortField, SerializerFeature.MapSortField);
    }

    /**
     * 输出JSON字符串
     *
     * @return
     */
    public String toJSONForConfig(SerializeConfig serializeConfig) {
        return JSONObject.toJSONString(toJsonObject(), serializeConfig, filter, SerializerFeature.WriteNullStringAsEmpty, SerializerFeature.WriteNullListAsEmpty, SerializerFeature.SortField, SerializerFeature.MapSortField);
    }

    /**
     * 输出JSON对象（FastJSON）
     * @return
     */
    public Object toJsonObject() {
        this.put(TAGCODE, type.getValue());
        if (type == JsonResultType.NETWORK_AUTHENTICATION_REQUIRED) {
            this.put(TAGURL, GlobalConstants.URL_LOGIN);
        }
        this.put(TAGMSG, this.getMessage());
        if (StringUtils.isNotBlank(this.getRemark())) {
            this.put(REMARK, this.getRemark());
        }
        return JSONObject.toJSON(this, JsonSerializeHandler.instance());
    }

    /**
     * 输出参数列表
     *
     * @return
     */
    public Map<String, Object> getResult() {
        this.put(TAGCODE, this.getType().getValue());
        return this;
    }

    /**
     * 尝试获取data数据
     * <p>
     * 该方法不做任何数据类型校验，不对任何错误进行处理，调用前需自行确认值是否获取正确
     *
     * @return T
     * @author ly
     */
    public <T> T getData() {
        return (T) getResult().get(TAGDATA);
    }

    /**
     * 获取data数据 - 无该类型时返回空
     *
     * @param tClass 泛型类
     * @return T 具体值
     * @author ly
     */
    public <T> T getData(Class<T> tClass) {
        Object o = getResult().get(TAGDATA);
        return tClass.isInstance(o) ? (T) o : null;
    }


    /**
     * 获得结果类型
     *
     * @return
     */
    public JsonResultType getType() {
        return type;
    }

    /**
     * 设置结果类型
     *
     * @param type
     * @return
     */
    public JsonResult setType(JsonResultType type) {
        this.type = type;
        this.setMessage(type.toString());
        this.put(TAGCODE, this.getType().getValue());
        return this;
    }

    /**
     * 返回消息
     *
     * @return
     */
    public String getMessage() {
        return message;
    }

    /**
     * 设置返回的消息
     *
     * @param message
     * @return
     */
    public JsonResult setMessage(String message) {
        this.message = message;
        this.put(TAGMSG, this.getMessage());
        return this;
    }

    /**
     * 获取备注信息
     *
     * @return
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置返回备注信息
     *
     * @param remark
     * @return
     */
    public JsonResult setRemark(String remark) {
        this.remark = remark;
        this.put(REMARK, remark);
        return this;
    }

    /**
     * 判断字符串是否是json对象
     * @param string
     * @return
     */
    private boolean isJsonObject(String string) {
        try {
            Object object = JSON.parse(string);
            if(object instanceof JSONObject) {
                return true;
            }else{
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 判断字符串是否是json集合对象
     * @param string
     * @return
     */
    private boolean isJsonArray(String string) {
        try {
            Object object = JSON.parse(string);
            if(object instanceof JSONArray) {
                return true;
            }else{
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }


}
