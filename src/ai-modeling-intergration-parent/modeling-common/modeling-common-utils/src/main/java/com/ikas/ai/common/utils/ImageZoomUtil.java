package com.ikas.ai.common.utils;

import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.AreaAveragingScaleFilter;
import java.awt.image.BufferedImage;
import java.awt.image.FilteredImageSource;
import java.io.*;

/**
 * 缩放图片.
 * @author 黄旭辉
 */
@Slf4j
public class ImageZoomUtil {

    /**
     * 测试用例.
     * @param args 参数
     * @throws Exception
     */
    public static void main(String[] args) throws Exception {
        String path = "F:\\图形\\壁纸\\1.gif";
        int width = 24;
        int height = 24;
        InputStream in = new FileInputStream(path);
        OutputStream out = new FileOutputStream("F:\\图形\\壁纸\\new.gif");
        zoom(in, out, width, height);

        log.debug("OK");
    }

    /**
     * 等比缩放图片.
     * @param input
     * @param output
     * @param width
     * @param height
     * @throws Exception
     */
    public static void zoom(InputStream input, OutputStream output, int width, int height) throws Exception {
        int length = input.available();
        byte[] bytes = new byte[length];
        input.read(bytes, 0, length);
        input.close();
        zoom(bytes, output, width, height);
    }

    /**
     * 等比缩放图片.
     * @param bytes 图片字节
     * @param output 输出流
     * @param width 宽
     * @param height 高
     * @throws Exception 异常
     */
    public static void zoom(byte[] bytes, OutputStream output, int width, int height) throws Exception {
        String imageType = ImageTypeUtil.getImageType(bytes);
        if (!imageType.equals("")) {
            InputStream isImage = new ByteArrayInputStream(bytes);
            BufferedImage image = ImageIO.read(isImage);
            // 原始大小
            int oldWidth = image.getWidth();
            int oldHeight = image.getHeight();
            if (height > 0 && oldWidth / oldHeight > width / height) {
                height = (int) ((double) oldHeight / oldWidth * width);
            } else {
                width = (int) ((double) oldWidth / oldHeight * height);
            }
            AreaAveragingScaleFilter areaAveragingScaleFilter = new AreaAveragingScaleFilter(width, height);
            FilteredImageSource filteredImageSource = new FilteredImageSource(image.getSource(),
                    areaAveragingScaleFilter);
            BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_3BYTE_BGR);
            Graphics graphics = bufferedImage.createGraphics();
            graphics.drawImage(component.createImage(filteredImageSource), 0, 0, null);
            ImageIO.write(bufferedImage, imageType, output);
        } else {
            throw new Exception("Can't zoom this image.");
        }
    }

    private static Component component = new Canvas();
}
