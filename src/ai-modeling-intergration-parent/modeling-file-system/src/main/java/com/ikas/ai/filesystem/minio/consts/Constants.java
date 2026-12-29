package com.ikas.ai.filesystem.minio.consts;

/**
 * dbh
 */
public class Constants {

    public static final String PREFIX = "MINIO:FILE:";
    /**
     * 保存文件所在路径的key，eg.FILE_MD5:1243jkalsjflkwaejklgjawe
     */
    public static final String FILE_MD5_KEY = PREFIX + "MD5:";


    /**
     * 文件上传状态
     */
    public static final String FILE_STATUS_KEY = PREFIX + "STATUS:";

}
