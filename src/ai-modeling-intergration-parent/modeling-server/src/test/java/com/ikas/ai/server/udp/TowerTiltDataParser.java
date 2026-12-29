package com.ikas.ai.server.udp;

import com.ikas.ai.common.utils.DateTimeUtil;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * 塔杆倾斜角度数据解析
 * @author dbh
 */
public class TowerTiltDataParser {

    public static void main(String[] args) {
        String data= "684642303031382A0014303030300001170B1C0E1907002800500014000CAB1668464230303138E60018303030300001170B1C0E19073E1999993E8000003D4CCCCC1B16";
         //String data =  684642303031382A0014303030300001170B1C0A1F39000A001400050003E91668464230303138E60018303030300001170B1C0A1F393D75C28F3DCCCCCD3CA3D70AEA16
         //String data = "684642303031382A0014303030300001170B1B13091800140028000A0006F21668464230303138E60018303030300001170B1B1309183DB851EB3E19999A3CF5C28F4116";
         //String data = "684642303031382A0014303030300001170B1B13091800140028000A0006F21668464230303138E60018303030300001170B1B1309183DB851EB3E19999A3CF5C28F4116";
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
        System.out.println("数据域长度：" + dataLength + "字节");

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

        // 解析第一包数据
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
        String temperatureStr = firstPackageData.substring(12, 16);
        System.out.println("1 号顺线方向杆塔斜角：" + angleCalculator(temperatureStr) + "°");

        // 1 号横线方向杆塔倾斜角
        String humidityStr = firstPackageData.substring(16, 20) ;
        System.out.println("1 号横线方向杆塔倾斜角：" + angleCalculator(humidityStr) + "°");

        // 2 号顺线方向杆塔倾斜角
        String pressureStr = firstPackageData.substring(20, 24);
        System.out.println("2 号顺线方向杆塔倾斜角：" + angleCalculator(pressureStr) + "°");

        // 2 号横线方向杆塔倾斜角
        String lineStr = firstPackageData.substring(24, 28);
        System.out.println("2 号横线方向杆塔倾斜角：" + angleCalculator(lineStr) + "°");

    }

    //解析数据
    //解析规则： 角度，采用大端模式，高字节的最高位代表角度的正负，为0表示角度为正，为1表示角度为负，除符号位外的总体数值除以除以100即实际的角度
    private static float angleCalculator(String hexString){
        byte[] bytes = new byte[2];

        for (int i = 0; i < 2; i++) {
            bytes[i] = (byte) Integer.parseInt(hexString.substring(i * 2, i * 2 + 2), 16);
        }

        int intValue = ((bytes[0] & 0x7F) << 8) | (bytes[1] & 0xFF);
        float angle = intValue / 100.0f;
        if ((bytes[0] & 0x80) != 0) {
            angle = -angle;
        }

        System.out.println("角度为：" + angle + " 度");
        return angle;
    }


    public void test(){
        String samplingTimeStr = "170b1b0c1718"; //2023年11月27日12时23分24秒
        LocalDateTime samplingTime = LocalDateTime.of(
                Integer.parseInt(samplingTimeStr.substring(0, 2),16) + 2000,
                Integer.parseInt(samplingTimeStr.substring(2, 4),16),
                Integer.parseInt(samplingTimeStr.substring(4, 6),16),
                Integer.parseInt(samplingTimeStr.substring(6, 8),16),
                Integer.parseInt(samplingTimeStr.substring(8, 10),16),
                Integer.parseInt(samplingTimeStr.substring(10, 12),16)
        );
        int parseInt = Integer.parseInt("1116", 16);
        System.out.println(parseInt);
        Long milliSecond = samplingTime.toInstant(ZoneOffset.of("+8")).toEpochMilli();
        milliSecond += parseInt;

        String date = samplingTime.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日HH时mm分ss秒"));
        System.out.println("采样时间：" + date);
        String dateTimeString = DateTimeUtil.getDateTimeString(new Date(milliSecond), false);
        System.out.println("dateTimeString = " +dateTimeString);
    }
}
