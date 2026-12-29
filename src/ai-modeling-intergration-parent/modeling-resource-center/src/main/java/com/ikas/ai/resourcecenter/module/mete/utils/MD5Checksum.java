package com.ikas.ai.resourcecenter.module.mete.utils;

import lombok.SneakyThrows;

import java.io.File;
import java.io.FileInputStream;
import java.security.MessageDigest;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/23 16:59
 */
public class MD5Checksum {

    @SneakyThrows
    public static byte[] createChecksum(String filename) {
        File file = new File(filename);
        FileInputStream fis = new FileInputStream(file);
        byte[] buffer = new byte[51200];
        MessageDigest complete = MessageDigest.getInstance("MD5");
        int numRead;
        do {
            numRead = fis.read(buffer);
            if (numRead > 0) {
                complete.update(buffer, 0, numRead);
            }
        } while (numRead != -1);
        fis.close();
        return complete.digest();
    }

    public static String getMD5Checksum(String filename) {
        byte[] b = createChecksum(filename);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < b.length; i++) {
            result.append(Integer.toString((b[i] & 0xff) + 0x100, 16).substring(1));
        }
        return result.toString();
    }

//    public static void main(String[] args) {
//        try {
//            long stime = System.currentTimeMillis();
//            String md5 = getMD5Checksum("D:\\Workspace\\数据导入\\数据源\\FILE_DS.csv");
//            System.out.println("MD5 Checksum: " + md5 + "    " + (System.currentTimeMillis() - stime));
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
}
