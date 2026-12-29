package com.ikas.ai.common.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * 路径相关常用列
 * @author 黄旭辉
 */
public class PathUtil {

    private static final String ENCODING = "utf-8";
    private static Logger logger = LoggerFactory.getLogger(PathUtil.class);

    /**
     * 获取调用类所在的路径
     * 调试环境获取bin目录，运行环境获取jar的目录，WEB项目获取classes目录
     * 返回的目录最后不包含目录分隔符
     * @return
     */
    public static String getBinOrJarPath() {
        String rtn = "";
        try {
            String invokeClassName = Thread.currentThread().getStackTrace()[2].getClassName();
            Class<?> invokeClazz = Class.forName(invokeClassName);
            String path = java.net.URLDecoder.decode(invokeClazz.getProtectionDomain().getCodeSource().getLocation().getFile(), ENCODING);
            rtn = path.replace("/", File.separator);
            if (rtn.startsWith("file:")) {
                rtn = path.substring(5);
            }
            if (rtn.endsWith(".jar")) {
                rtn = path.substring(0, rtn.lastIndexOf(File.separator) + 1);
            } else if (rtn.endsWith(".class")) {
                String splitStr = "classes";
                rtn = path.substring(0, rtn.indexOf(splitStr) + splitStr.length());
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return rtn;
    }

    public static String getLibPath() {
        try {
            String path = java.net.URLDecoder.decode(PathUtil.class.getProtectionDomain().getCodeSource().getLocation().getFile(), ENCODING);
            path = path.replace("/", File.separator);
            if (path.endsWith(File.separator)) {
                path = path.substring(0, path.length() - 1);
            }
            if (path.startsWith("file:")) {
                path = path.substring(5);
            }
            String libPath = "";
            if (path.endsWith(".jar")) {
                libPath = path.substring(0, path.lastIndexOf(File.separator));
            } else {
                libPath = path;
            }
            String rtn = null;
            if (!libPath.endsWith(File.separator)) {
                rtn = libPath + File.separator;
            } else {
                rtn = libPath;
            }
            if (rtn.startsWith("\\")) {
                return rtn.substring(1);
            } else {
                return rtn;
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return "";
        }
    }

    /**
     * 获得类所在的路径
     * @param clazz
     * @return
     */
    public static String getAppPath(Class<?> clazz) {
        String str = clazz.getProtectionDomain().getCodeSource().getLocation().getFile();
        try {
            str = java.net.URLDecoder.decode(str, ENCODING);
        } catch (Exception e) {
            logger.error(String.format("Decode URL throw exception %s", e.getMessage()), e);
            return "";
        }
        return getPath(str);
    }

    private static String getPath(String str) {
        int intStart = str.indexOf('/');
        if (intStart < 0) {
            intStart = 0;
        }
        int intEnd = str.lastIndexOf("!/");
        if (intEnd < 0) {
            intEnd = str.lastIndexOf('/') + 1;
        } else {
            intEnd = str.substring(0, intEnd).lastIndexOf('/') + 1;
        }
        if (intEnd < 0) {
            intEnd = str.length();
        }
        str = str.substring(intStart, intEnd);
        if (str.indexOf("!/") != -1) {
            return getPath(str);
        }
        return str;
    }

    public static void main(String[] args) {
        String filePath = PathUtil.getLibPath() + "bin/ServiceConfig.xml";
        filePath = filePath.replace('/', '\\');
        logger.debug(filePath);
        File file = new File(filePath);
        if (!file.exists()) {
            logger.debug("File not exit.");
        }

        String str = PathUtil.getBinOrJarPath();
        logger.debug(str);
    }

}
