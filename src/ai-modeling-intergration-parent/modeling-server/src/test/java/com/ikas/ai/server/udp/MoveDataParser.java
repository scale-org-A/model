package com.ikas.ai.server.udp;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 位移数据解析
 * @author dbh
 */
public class MoveDataParser {

    public static void main(String[] args) {
        String data = "68464230303138E60018303030300001170B1B1309183DB851EB3E19999A3CF5C28F4116";
        parseData(data);
    }

    public static void parseData(String data) {
        // 解析起始码
        String startCode = data.substring(0, 2);
        System.out.println("起始码：" + startCode);

        // 解析装置号码
        String deviceCode = data.substring(2, 14);
        System.out.println("装置号码：" + deviceCode);

        // 解析控制字
        String controlWord = data.substring(14, 16);
        System.out.println("控制字：" + controlWord);

        // 解析数据域长度
        String dataLengthStr = data.substring(16, 20);
        int dataLength = Integer.parseInt(dataLengthStr, 16);
        System.out.println("数据域长度：" + dataLength );

        // 解析数据域
        String dataField = data.substring(20, 20 + dataLength * 2);
        System.out.println("数据域原始报文：" + dataField);
        parseDataField(dataField);

        // 解析校验码
        String checksum = data.substring(data.length() - 4, data.length() - 2);
        System.out.println("校验码：" + checksum);

        // 解析结束码
        String endCode = data.substring(data.length() - 2);
        System.out.println("结束码：" + endCode);
    }

    public static void parseDataField(String dataField) {
        //密文认证
        String pwd = dataField.substring(0, 8);
        System.out.println("密文认证：" + pwd);
        // 解析帧标识
        String frameIdentifier = dataField.substring(8, 10);
        System.out.println("帧标识：" + frameIdentifier);

        // 解析包数
        String packageCount = dataField.substring(10, 12);
        System.out.println("包数：" + packageCount);

        // 解析包数据
        String firstPackageData = dataField.substring(12);
        parseFirstPackageData(firstPackageData);
    }

    public static void parseFirstPackageData(String firstPackageData) {
        // 解析采样时间
        String samplingTimeStr = firstPackageData.substring(0, 12);
        LocalDateTime samplingTime = LocalDateTime.of(
                Integer.parseInt(samplingTimeStr.substring(0, 2),16) + 2000,
                Integer.parseInt(samplingTimeStr.substring(2, 4),16),
                Integer.parseInt(samplingTimeStr.substring(4, 6),16),
                Integer.parseInt(samplingTimeStr.substring(6, 8),16),
                Integer.parseInt(samplingTimeStr.substring(8, 10),16),
                Integer.parseInt(samplingTimeStr.substring(10, 12),16)
        );
        System.out.println("采样时间：" + samplingTime.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日HH时mm分ss秒")));

        //1 号顺线方向杆塔斜角
        String temperatureStr = firstPackageData.substring(12, 20);
        System.out.println("X 轴位移：" + calculate_displacement(temperatureStr) + "mm");

        // 1 号横线方向杆塔倾斜角
        String humidityStr = firstPackageData.substring(20, 28) ;
        System.out.println("Y 轴位移：" + calculate_displacement(humidityStr) + "mm");

        // 2 号顺线方向杆塔倾斜角
        String pressureStr = firstPackageData.substring(28, 36);
        System.out.println("Z 轴位移：" + calculate_displacement(pressureStr) + "mm");

    }

    private static byte[] calBytes(String hexString){
        byte[] bytes = new byte[4];

        for (int i = 0; i < 4; i++) {
            bytes[i] = (byte) Integer.parseInt(hexString.substring(i * 2, i * 2 + 2), 16);
        }

        System.out.print("byte[] bytes = {");
        for (int i = 0; i < 4; i++) {
            System.out.print("(byte)0x" + String.format("%02X", bytes[i]));
            if (i < 3) {
                System.out.print(", ");
            }
        }
        System.out.println("};");
        return bytes;
    }

    //计算位移方法
    private static float calculate_displacement(String hexString){
        byte[] bytes = calBytes(hexString);
        // 将字节数组转换为浮点数
        int intValue = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).getInt();
        float value = Float.intBitsToFloat(Integer.reverseBytes(intValue));

        System.out.println("位移值: " + value + "mm");
        return 0;
    }

}
