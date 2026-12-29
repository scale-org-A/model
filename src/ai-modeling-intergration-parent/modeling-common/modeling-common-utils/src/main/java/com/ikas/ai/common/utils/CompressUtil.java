package com.ikas.ai.common.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * 文件压缩处理工具类
 */
@Slf4j
public class CompressUtil {


    /**
     * 进行GZIP压缩
     * @param data 原始数据
     * @return 压缩后的数据
     */
    public static byte[] compressGZIP(byte[] data) {
        log.debug("CompressGZIP begin data length=" + data.length);
        GZIPOutputStream out = null;
        byte[] gzipdata = null;
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        try {
            out = new GZIPOutputStream(byteStream);
            out.write(data);
            out.finish();
            out.close();
            gzipdata = byteStream.toByteArray();
            byteStream.close();
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            return null;
        }

        log.debug("CompressGZIP end data length=" + gzipdata.length);
        return gzipdata;
    }

    /**
     * 对GZIP数据解压缩
     * @param gzipData GZIP数据
     * @return 解压缩后的原始数据
     */
    public static byte[] unCompressGZIP(byte[] gzipData) {
        byte[] bytedata = null;
        log.debug("UnCompressGZIP begin data length=" + gzipData.length);
        // 解压缩
        try {
            GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(gzipData), gzipData.length);
            ByteArrayOutputStream outgzip = new ByteArrayOutputStream();
            byte[] buf = new byte[65535];
            int len = 0;

            while ((len = gzip.read(buf)) > 0) {
                outgzip.write(buf, 0, len);
            }
            bytedata = outgzip.toByteArray();

            outgzip.close();
            gzip.close();
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            return null;
        }
        log.debug("UnCompressGZIP End data length=" + bytedata.length);
        return bytedata;
    }
}
