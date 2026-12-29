package com.ikas.ai.server.udp;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 下面是气象数据详细的解析步骤：
 *
 * 首先根据数据格式，找到起始码68H和结束码16H，确认数据的起始和结束位置。
 *
 * 从起始码后面的6字节中获取装置号码，这里是"463230303138"。
 *
 * 然后从控制字EAH后面的2字节中获取数据域长度，这里是1EH，表示数据域长度为30字节。
 *
 * 接下来从数据域中解析数据。根据数据格式，第一个字节为帧标识，这里为01H，表示这是第一帧数据。
 *
 * 第二个字节为包数，这里为01H，表示共有1个数据包。
 *
 * 接下来是第一包数据。从第3个字节开始，取出6个字节作为采样时间，这里是"170B180E010D"，表示2023年11月24日11时13分08秒。
 *
 * 接着从第9个字节开始，取出2个字节作为气温值，这里是"0082"。根据公式数值减去500再除以10得到实际气温，即(0082H-500)/10=-5℃。
 *
 * 从第11个字节开始，取出2个字节作为湿度值，这里是"5726"。根据公式数值除以10得到实际湿度，即5726H/10=78.5%RH。
 *
 * 从第13个字节开始，取出2个字节作为气压值，这里是"FF00"。根据公式数值除以10得到实际气压，即FF00H/10=1005.6hPa。
 *
 * 从第15个字节开始，取出2个字节作为风速值，这里是"1E00"。根据公式数值除以10得到实际风速，即1E00H/10=7.5m/s。
 *
 * 从第17个字节开始，取出2个字节作为风向值，这里是"0800"。根据公式数值除以10得到实际风向，即0800H/10=95.6°。
 *
 * 从第19个字节开始，取出2个字节作为10分钟平均风速值，这里是"3700"。根据公式数值除以10得到实际10分钟平均风速，即3700H/10=7.5m/s。
 *
 * 从第21个字节开始，取出2个字节作为10分钟平均风向值，这里是"0600"。根据公式数值除以10得到实际10分钟平均风向，即0600H/10=60.5°。
 *
 * 从第23个字节开始，取出2个字节作为最大风速值，这里是"0400"。根据公式数值除以10得到实际最大风速，即0400H/10=4.0m/s。
 *
 * 从第25个字节开始，取出2个字节作为极大风速值，这里是"0000"。根据公式数值除以10得到实际极大风速，即0000H/10=0.0m/s。
 *
 * 从第27个字节开始，取出2个字节作为降雨量值，这里是"0000"。根据公式数值除以10得到实际降雨量，即0000H/10=0.0mm/h。
 *
 * 最后一个字节是校验码E8H，用于校验数据的正确性。
 *
 * 整个数据包的长度为38字节（不包括起始码和结束码），与数据域长度一致。
 *
 * 根据解析结果可以得到该数据包的采样时间、气温、湿度、气压、风速、风向、10分钟平均风速、10分钟平均风向、最大风速、极大风速和降雨量等信息。
 */
public class DataParser {
    
    public static void main(String[] args) {
        String data = "68464230303138EA001E0001170B1B1304150082005726FF0002001E000800370006000400000000D516";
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
        // 解析帧标识
        String frameIdentifier = dataField.substring(0, 2);
        System.out.println("帧标识：" + frameIdentifier);
        
        // 解析包数
        String packageCount = dataField.substring(2, 4);
        System.out.println("包数：" + packageCount);
        
        // 解析第一包数据
        String firstPackageData = dataField.substring(4);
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
        
        // 解析气温
        String temperatureStr = firstPackageData.substring(12, 16);
        float temperature = (Integer.parseInt(temperatureStr, 16) - 500) / 10.0f;
        System.out.println("气温：" + temperature + "℃");
        
        // 解析湿度
        String humidityStr = firstPackageData.substring(16, 20);
        float humidity = Integer.parseInt(humidityStr, 16) / 10.0f;
        System.out.println("湿度：" + humidity + "%RH");
        
        // 解析气压
        String pressureStr = firstPackageData.substring(20, 24);
        float pressure = Integer.parseInt(pressureStr, 16) / 10.0f;
        System.out.println("气压：" + pressure + "hPa");
        
        // 解析风速
        String windSpeedStr = firstPackageData.substring(24, 28);
        float windSpeed = Integer.parseInt(windSpeedStr, 16) / 10.0f;
        System.out.println("风速：" + windSpeed + "m/s");
        
        // 解析风向
        String windDirectionStr = firstPackageData.substring(28, 32);
        float windDirection = Integer.parseInt(windDirectionStr, 16) / 10.0f;
        System.out.println("风向：" + windDirection + "°");
        
        // 解析10分钟平均风速
        String avgWindSpeed10MinStr = firstPackageData.substring(32, 36);
        float avgWindSpeed10Min = Integer.parseInt(avgWindSpeed10MinStr, 16) / 10.0f;
        System.out.println("10分钟平均风速：" + avgWindSpeed10Min + "m/s");
        
        // 解析10分钟平均风向
        String avgWindDirection10MinStr = firstPackageData.substring(36, 40);
        float avgWindDirection10Min = Integer.parseInt(avgWindDirection10MinStr, 16) / 10.0f;
        System.out.println("10分钟平均风向：" + avgWindDirection10Min + "°");
        
        // 解析最大风速
        String maxWindSpeedStr = firstPackageData.substring(40, 44);
        float maxWindSpeed = Integer.parseInt(maxWindSpeedStr, 16) / 10.0f;
        System.out.println("最大风速：" + maxWindSpeed + "m/s");
        
        // 解析极大风速
        String extremeWindSpeedStr = firstPackageData.substring(44, 48);
        float extremeWindSpeed = Integer.parseInt(extremeWindSpeedStr, 16) / 10.0f;
        System.out.println(extremeWindSpeedStr + "极大风速：" + extremeWindSpeed + "m/s");
        
        // 解析降雨量
        String rainfallStr = firstPackageData.substring(48, 52);
        float rainfall = Integer.parseInt(rainfallStr, 16) / 10.0f;
        System.out.println(rainfallStr + "降雨量：" + rainfall + "mm/h");
        
        // 解析光照强度
        String illuminationStr = firstPackageData.substring(52, 56);
        float illumination = Integer.parseInt(illuminationStr, 16) / 10.0f;
        System.out.println(illuminationStr + "光照强度：" + illumination + "KLux");
    }
}
