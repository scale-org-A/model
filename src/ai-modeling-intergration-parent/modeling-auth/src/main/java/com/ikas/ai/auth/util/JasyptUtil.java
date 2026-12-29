package com.ikas.ai.auth.util;

import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;
import org.jasypt.encryption.pbe.config.EnvironmentStringPBEConfig;
import org.jasypt.util.text.BasicTextEncryptor;

public class JasyptUtil {
    public static void main(String[] args) {
 
        //你需要加密的密码,我这里数据库密码是123456
        String password = "ikasinfo123";
        BasicTextEncryptor encryptor = new BasicTextEncryptor();
        //秘钥.秘钥无所谓,是自己加密的
        encryptor.setPassword("abcdefghijkIkaslmnopqrstuvwxyz=");
        //密码进行加密
 
        String newPassword = encryptor.encrypt(password);
 
        System.out.println("加密后密码：" + newPassword);

        System.out.println("================解密处理===================");
        //需要解密的字符串
        String str = "oL5qkbYJAFYuIP1ZriiGnp1VO4tXLEcd";
        String decrypt = encryptor.decrypt(str);
        System.out.println("解密后明文密码：" + decrypt);
    }

    /**
     * 加密
     * @param plaintext 明文
     * @param salt 盐值/秘钥
     * @return
     */
    public static String encrypt(String plaintext, String salt) {
        StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
        EnvironmentStringPBEConfig config = new EnvironmentStringPBEConfig();
        // 指定算法
        config.setAlgorithm("PBEWithMD5AndDES");
        // 指定秘钥，和yml配置文件中保持一致
        config.setPassword(salt);
        encryptor.setConfig(config);
        // 生成加密数据
        return encryptor.encrypt(plaintext);
    }

    /**
     * 解密
     * @param data 加密后数据
     * @param salt 盐值
     * @return
     */
    public static String decrypt(String data,String salt) {
        StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
        EnvironmentStringPBEConfig config = new EnvironmentStringPBEConfig();
        config.setAlgorithm("PBEWithMD5AndDES");
        config.setPassword(salt);
        encryptor.setConfig(config);
        // 解密数据
        return encryptor.decrypt(data);
    }
}