package com.ikas.ai.common.constant;



/**
 * 微服务标志
 * @author dbh
 */
public class ServiceNameConstants {

    /**
     * 认证服务serviceid
     */
    public static final String AUTH_SERVICE = "modeling-auth";

    /**
     * 后台管理serviceid
     */
    public static final String MODELING_SERVICE = "modeling-server";

    /**
     * 文件服务serviceid
     */
    public static final String FILE_SERVICE = "modeling-file";

    /**
     * 流程服务serviceid
     */
    public static final String MODELING_FLOW_SERVICE = "modeling-flow";

    /**
     * 资源中心serviceid
     */
    public static final String MODELING_RESOURCE_CENTER = "modeling-resource-center";

    /**
     * datax serviceid
     */
    public static final String MODELING_DATAX = "modeling-datax";

    /**
     * license serviceid
     */
    public static final String MODELING_LICENSE = "modeling-license";


    /**
     * 获取服务名称
     * @param key
     * @return
     */
    public static String getServiceName(String key){
        if(key == null || key.length() == 0){
            return null;
        }
        String replace = key.replace("modeling-", "");
        String result = new StringBuffer("/").append(replace).toString();
        return result;
    }


}
