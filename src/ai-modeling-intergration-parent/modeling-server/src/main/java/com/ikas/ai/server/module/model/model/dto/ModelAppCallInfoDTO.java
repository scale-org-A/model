package com.ikas.ai.server.module.model.model.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 模型应用调用指南返回对象
 *
 * @author lv.yi
 */
@Data
public class ModelAppCallInfoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 名称
     */
    private String name;

    /**
     * 描述
     */
    private String desc;

    /**
     * 工程名
     */
    private String projectName;

    /**
     * 工程名
     */
    private String flowName;

    /**
     * UUID - appId
     */
    private String appId;

    /**
     * 服务地址
     */
    private String url;

    /**
     * 调用基本信息
     */
    private JSONObject baseInfo;

    /**
     * 路径参数
     */
    private List<Param> path;

    /**
     * 路径参数
     */
    private List<Param> head;

    /**
     * 请求参数
     */
    private List<Param> input;

    /**
     * 返回参数
     */
    private List<Param> output;

    /**
     * 初始化基本信息
     */
    public ModelAppCallInfoDTO() {
        baseInfo = new JSONObject();
        baseInfo.put("timeout", "120");
        baseInfo.put("type", "RESTful");
        baseInfo.put("method", "POST");
        baseInfo.put("format", "JSON");
        baseInfo.put("returnFormat", "JSON");
    }

    /**
     * 参数
     */
    @Data
    public static class Param implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 参数名
         */
        private String name;

        /**
         * 参数编码
         */
        private String code;

        /**
         * 是否必须
         */
        private Integer required;

        /**
         * 类型 1: 数字 2: 字符 3: 对象 4: 数组
         */
        private String type;

        /**
         * 格式
         */
        private String pattern;

        /**
         * 备注
         */
        private String remark;

        /**
         * 示例
         */
        private String example;

        /**
         * 子参数
         */
        private List<Param> sub;

        /**
         * 返回参数获取
         *
         * @param data data参数
         * @return 完成的返回结果
         */
        public static List<Param> returnParam(List<Param> data) {
            List<Param> out = new ArrayList<>();
            // code
            out.add(param("返回编码", "code", "int",1, "200", ""));
            // msg
            out.add(param("备注信息", "msg","string", 1, "OK", ""));
            // data
            if (CollectionUtils.isEmpty(data)) {
                out.add(param("返回结果", "data", "string",1, "", ""));
                return out;
            }
            Param obj = param("返回结果", "data","object", 1, "", "");
            obj.setSub(data);
            out.add(obj);
            return out;
        }

        /**
         * 请求参数Header
         */
        public static List<Param> headerParam() {
            // 设置Head参数
            ModelAppCallInfoDTO.Param headerContentType = ModelAppCallInfoDTO.Param.param(
                    "内容类型", "Content-Type", "string",1, "application/json", "");
            ModelAppCallInfoDTO.Param headerToken = ModelAppCallInfoDTO.Param.param(
                    "调用令牌", "token", "string",1, "xxxxx.xxxx.xxxx", "通过用户Token认证API获取, 详情参考");
            return Arrays.asList(headerContentType, headerToken);
        }

        /**
         * 设置数字型参数
         *
         * @param name     名称
         * @param code     编码
         * @param required 是否必须
         * @param ex       示例
         * @param remark   备注
         * @return 参数
         */
        public static Param param(String name, String code,String type, Integer required, String ex, String remark) {
            Param param = new Param();
            param.name = name;
            param.code = code;
            param.type = type;
            param.required = required;
            param.example = ex;
            param.remark = remark;
            return param;
        }
//
//        /**
//         * 设置字符型参数
//         *
//         * @param name     名称
//         * @param code     编码
//         * @param required 是否必须
//         * @param ex       示例
//         * @param remark   备注
//         * @return 参数
//         */
//        public static Param str(String name, String code, Integer required, String ex, String remark) {
//            Param param = new Param();
//            param.name = name;
//            param.code = code;
//            param.type = 2;
//            param.required = required;
//            param.example = ex;
//            param.remark = remark;
//            return param;
//        }
//
//        /**
//         * 设置对象型参数
//         *
//         * @param name     名称
//         * @param code     编码
//         * @param required 是否必须
//         * @param ex       示例
//         * @param remark   备注
//         * @return 参数
//         */
//        public static Param obj(String name, String code, Integer required, String ex, String remark) {
//            Param param = new Param();
//            param.name = name;
//            param.code = code;
//            param.type = 3;
//            param.required = required;
//            param.example = ex;
//            param.remark = remark;
//            return param;
//        }
    }
}