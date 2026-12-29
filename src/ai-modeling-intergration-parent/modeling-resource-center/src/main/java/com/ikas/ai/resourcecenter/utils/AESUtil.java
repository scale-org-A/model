package com.ikas.ai.resourcecenter.utils;

import com.alibaba.fastjson.JSON;
import com.ikas.base.util.SpringContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

@Slf4j
public class AESUtil {

    public static String encrypt(String src, String securityKey) {
        try {
            SecretKeySpec secretKeySpec = keyGen(securityKey);
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
            return Base64.encodeBase64String(cipher.doFinal(src.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String decrypt(String src, String securityKey) throws Exception {
        SecretKeySpec secretKeySpec = keyGen(securityKey);
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
        return new String(cipher.doFinal(Base64.decodeBase64(src)));
    }

    public static String encrypt(String src) {
        return encrypt(src, SpringContextHolder.getTokenSecret());
    }

    public static String decrypt(String src) throws Exception {
        return decrypt(src, SpringContextHolder.getTokenSecret());
    }

    public static String encrypt(Object obj, String securityKey) {
        return encrypt(JSON.toJSONString(obj), securityKey);
    }

    public static <T> T decrypt(String src, String securityKey, Class<T> clz) {
        try {
            String json = decrypt(src, securityKey);
            return JSON.parseObject(json, clz);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    private static SecretKeySpec keyGen(String securityKey) throws Exception {
        KeyGenerator kgen = KeyGenerator.getInstance("AES");
        SecureRandom secureRandom = SecureRandom.getInstance("SHA1PRNG");
        secureRandom.setSeed(securityKey.getBytes(StandardCharsets.UTF_8));
        kgen.init(128, secureRandom);
        SecretKey secretKey = kgen.generateKey();
        byte[] encoded = secretKey.getEncoded();
        return new SecretKeySpec(encoded, "AES");
    }

}
