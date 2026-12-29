package com.ikas.ai.server.tdengine;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.file.FileMode;
import cn.hutool.core.util.StrUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.common.utils.IOUtil;
import com.ikas.ai.utils.FileUtil;
import com.taosdata.jdbc.TSDBDriver;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.mutable.MutableInt;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * @Description: 磨煤機操作
 * @Author: qi.yilai
 * @Date: 2022/9/5 10:39
 * @Version: 1.0.0
 **/
@Slf4j
public class MMJOperation {
    private static final String CREATE_SUPER_TABLE_SQL = "CREATE STABLE mmj_meters (time TIMESTAMP, value FLOAT) TAGS (meter_name NCHAR(100), meter_cn_name NCHAR(300))";
    private static final String CREATE_TABLE_SQL = "CREATE TABLE IF NOT EXISTS `%s` USING mmj_meters tags ('%s', '%s')";
    private static final String INSERT_SQL = "INSERT INTO `%s` VALUES (%d, %f)";
    private static final String INSERT_SQL_APPEND = "(%d, %f)";

    private static final Map<String, String> map = Maps.newHashMap();

    static {
        map.put("C1.PITOPI.N5DCS.50HFB10AF010XC01", "A给煤机给煤量控制指令");
        map.put("C1.PITOPI.N5DCS.50HFB10AF010XG04", "A给煤机给煤");
        map.put("C1.PITOPI.N5DCS.50HFB10AF010XQ01", "A给煤机给煤量反馈信号");
        map.put("C1.PITOPI.N5DCS.FDRACOALFLOW", "A给煤机给煤量");
        map.put("C1.PITOPI.N5DCS.50DPU01DO018", "A磨煤机跳闸");
        map.put("C1.PITOPI.N5DCS.50DPU05AO003", "机组实际负荷");
        map.put("C1.PITOPI.N5DCS.50DPU05AO004", "机组符合指令");
        map.put("C1.PITOPI.N5DCS.50DPU05AO005", "DCS接收到的AGC负荷");
        map.put("C1.PITOPI.N5DCS.50HFC10AE001XC01", "A磨旋转分离器变频电机频率给定");
        map.put("C1.PITOPI.N5DCS.50HFC10AE001XG01", "A磨旋转分离器变频电机运行");
        map.put("C1.PITOPI.N5DCS.50HFC10AE001XG02", "A磨旋转分离器变频电机停止");
        map.put("C1.PITOPI.N5DCS.50HFC10AE001XG03", "A磨旋转分离器变频器运行");
        map.put("C1.PITOPI.N5DCS.50HFC10AE001XG04", "A磨旋转分离器变频器停止");
        map.put("C1.PITOPI.N5DCS.50HFC10AE001XG05", "A磨旋转分离器控制柜远控方式");
        map.put("C1.PITOPI.N5DCS.50HFC10AE001XQ01", "A磨旋转分离器变频电机频率反馈");
        map.put("C1.PITOPI.N5DCS.50HFC10AE001XQ02", "A磨旋转分离器变频电机电流反馈");
        map.put("C1.PITOPI.N5DCS.50HFC10AE001XT01", "A磨旋转分离器变频电机启动指令");
        map.put("C1.PITOPI.N5DCS.50HFC10AE001XT02", "A磨旋转分离器变频电机停止指令");
        map.put("C1.PITOPI.N5DCS.50HFC10AE001XW02", "A磨旋转分离器变频器故障复位");
        map.put("C1.PITOPI.N5DCS.50HFC10AJ001CE01", "磨煤机主电机A电流");
        map.put("C1.PITOPI.N5DCS.50HFC10AJ001XG01", "A磨主电机运行");
        map.put("C1.PITOPI.N5DCS.50HFC10AJ001XG02", "A磨主电机停止");
        map.put("C1.PITOPI.N5DCS.50HFC10AJ001XG05", "A磨主电机远方控制方式");
        map.put("C1.PITOPI.N5DCS.50HFC10AJ001XG10", "A磨主电机停止(SOE)");
        map.put("C1.PITOPI.N5DCS.50HFC10AJ001XT01", "A磨主电机启动指令");
        map.put("C1.PITOPI.N5DCS.50HFC10AJ001XT02", "A磨主电机停止指令");
        map.put("C1.PITOPI.N5DCS.50HFC10AJ001XW01", "A磨主电机保护动作");
        map.put("C1.PITOPI.N5DCS.50HFC10AJ001XW02", "A磨主电机故障跳机");
        map.put("C1.PITOPI.N5DCS.50HFC10AJ001XW06", "磨煤机主电机A控制回路电源消失");
        map.put("C1.PITOPI.N5DCS.50HFC10AP001XG01", "A磨旋转分离器润滑油泵运行");
        map.put("C1.PITOPI.N5DCS.50HFC10AP001XG02", "A磨旋转分离器润滑油泵停止");
        map.put("C1.PITOPI.N5DCS.50HFC10AP001XT01", "A磨旋转分离器润滑油泵启动指令");
        map.put("C1.PITOPI.N5DCS.50HFC10AP001XT02", "A磨旋转分离器润滑油泵停止指令");
        map.put("C1.PITOPI.N5DCS.50HFC10AP001XW01", "A磨旋转分离器润滑油泵电机故障");
        map.put("C1.PITOPI.N5DCS.50HFC10AP001XW02", "A磨旋转分离器润滑故障");
        map.put("C1.PITOPI.N5DCS.50HFC10CF301-L", "A磨旋转分离器润滑油流量低");
        map.put("C1.PITOPI.N5DCS.50HFC10CG311", "A磨主电机与盘车装置联锁");
        map.put("C1.PITOPI.N5DCS.50HFC10CL301-L", "A磨旋转分离器油池液位低");
        map.put("C1.PITOPI.N5DCS.50HFC10CQ001", "A磨煤机CO浓度");
        map.put("C1.PITOPI.N5DCS.50HFC10CQ301-H", "A磨煤机CO浓度高");
        map.put("C1.PITOPI.N5DCS.50HFC10CQ302-N", "A磨煤机CO检测仪表故障");
        map.put("C1.PITOPI.N5DCS.50HFC10CS001", "A磨旋转分离器旋转体转速");
        map.put("C1.PITOPI.N5DCS.50HFC10CT001", "A磨旋转分离器风粉混合物温度1");
        map.put("C1.PITOPI.N5DCS.50HFC10CT002", "A磨旋转分离器风粉混合物温度2");
        map.put("C1.PITOPI.N5DCS.50HFC10CT003", "A磨旋转分离器风粉混合物温度3");
        map.put("C1.PITOPI.N5DCS.50HFC10CT004", "A磨旋转分离器上部轴承温度");
        map.put("C1.PITOPI.N5DCS.50HFC10CT005", "A磨旋转分离器下部轴承温度");
        map.put("C1.PITOPI.N5DCS.50HFC10CT011", "A磨主电动机上轴承温度");
        map.put("C1.PITOPI.N5DCS.50HFC10CT012", "A磨主电动机下轴承温度");
        map.put("C1.PITOPI.N5DCS.50HFC10CT013", "A磨主电动机绕组温度1");
        map.put("C1.PITOPI.N5DCS.50HFC10CT014", "A磨主电动机绕组温度2");
        map.put("C1.PITOPI.N5DCS.50HFC10CT015", "A磨主电动机绕组温度3");
        map.put("C1.PITOPI.N5DCS.50HFC11AA101XC01", "A磨液压站反作用力比例溢流阀");
        map.put("C1.PITOPI.N5DCS.50HFC11AA101XC02", "A磨液压站加载比例溢流阀位控制");
        map.put("C1.PITOPI.N5DCS.50HFC11AP001XG01", "A磨液压站加载油泵电机运行");
        map.put("C1.PITOPI.N5DCS.50HFC11AP001XG02", "A磨液压站加载油泵电机停止");
        map.put("C1.PITOPI.N5DCS.50HFC11AP001XG05", "A磨油站电机远方控制方式");
        map.put("C1.PITOPI.N5DCS.50HFC11AP001XT01", "A磨液压站加载油泵电机启动指令");
        map.put("C1.PITOPI.N5DCS.50HFC11AP001XT02", "A磨液压站加载油泵电机停止指令");
        map.put("C1.PITOPI.N5DCS.50HFC11AP001XW01", "A磨液压站加载电机油泵故障");
        map.put("C1.PITOPI.N5DCS.50HFC11CG301", "A磨#1磨辊提升到位");
        map.put("C1.PITOPI.N5DCS.50HFC11CG302", "A磨#2磨辊提升到位");
        map.put("C1.PITOPI.N5DCS.50HFC11CG303", "A磨#3磨辊提升到位");
        map.put("C1.PITOPI.N5DCS.50HFC11CL301-L", "A磨液压站油箱油位低");
        map.put("C1.PITOPI.N5DCS.50HFC11CL301-LL", "A磨液压站油箱油位低低");
        map.put("C1.PITOPI.N5DCS.50HFC11CP001", "A磨反作用力加载油压力");
        map.put("C1.PITOPI.N5DCS.50HFC11CP002", "A磨磨辊加载油压力");
        map.put("C1.PITOPI.N5DCS.50HFC11CP301-H", "A磨滤油器A路压差高");
        map.put("C1.PITOPI.N5DCS.50HFC11CP302-H", "A磨滤油器B路压差高");
        map.put("C1.PITOPI.N5DCS.50HFC11CT001", "A磨液压站油箱温度");
        map.put("C1.PITOPI.N5DCS.50HFC12AH001XG01", "A磨润滑站电加热器运行");
        map.put("C1.PITOPI.N5DCS.50HFC12AH001XG02", "A磨润滑站电加热器停止");
        map.put("C1.PITOPI.N5DCS.50HFC12AH001XT01", "A磨润滑站电加热器启动指令");
        map.put("C1.PITOPI.N5DCS.50HFC12AH001XT02", "A磨润滑站电加热器停止指令");
        map.put("C1.PITOPI.N5DCS.50HFC12AH001XW01", "A磨润滑站电加热器故障");
        map.put("C1.PITOPI.N5DCS.50HFC12AH002XG01", "A磨减速机油箱电加热器运行");
        map.put("C1.PITOPI.N5DCS.50HFC12AH002XG02", "A磨减速机油箱电加热器停止");
        map.put("C1.PITOPI.N5DCS.50HFC12AH002XT01", "A磨减速机油箱电加热器启动指令");
        map.put("C1.PITOPI.N5DCS.50HFC12AH002XT02", "A磨减速机油箱电加热器停止指令");
        map.put("C1.PITOPI.N5DCS.50HFC12AH002XW01", "A磨减速机油箱电加热器故障");
        map.put("C1.PITOPI.N5DCS.50HFC12AP001XG01", "A磨#1润滑油泵运行");
        map.put("C1.PITOPI.N5DCS.50HFC12AP001XG02", "A磨#1润滑油泵停止");
        map.put("C1.PITOPI.N5DCS.50HFC12AP001XT01", "A磨#1润滑油泵启动指令");
        map.put("C1.PITOPI.N5DCS.50HFC12AP001XT02", "A磨#1润滑油泵停止指令");
        map.put("C1.PITOPI.N5DCS.50HFC12AP001XW01", "A磨#1润滑油泵故障");
        map.put("C1.PITOPI.N5DCS.50HFC12AP002XG01", "A磨#2润滑油泵运行");
        map.put("C1.PITOPI.N5DCS.50HFC12AP002XG02", "A磨#2润滑油泵停止");
        map.put("C1.PITOPI.N5DCS.50HFC12AP002XT01", "A磨#2润滑油泵启动指令");
        map.put("C1.PITOPI.N5DCS.50HFC12AP002XT02", "A磨#2润滑油泵停止指令");
        map.put("C1.PITOPI.N5DCS.50HFC12AP002XW01", "A磨#2润滑油泵故障");
        map.put("C1.PITOPI.N5DCS.50HFC12CP001", "A磨油分配器前油压");
        map.put("C1.PITOPI.N5DCS.50HFC12CP301-H", "A磨润滑油过滤器的压差高");
        map.put("C1.PITOPI.N5DCS.50HFC12CT001", "A磨推力轴承油槽油温1");
        map.put("C1.PITOPI.N5DCS.50HFC12CT002", "A磨推力轴承油槽油温2");
        map.put("C1.PITOPI.N5DCS.50HFC12CT003", "A磨推力轴承油槽油温3");
        map.put("C1.PITOPI.N5DCS.50HFC12CT004", "A磨推力轴承油槽油温4");
        map.put("C1.PITOPI.N5DCS.50HFC12CT005", "A磨减速机输入油温");
        map.put("C1.PITOPI.N5DCS.50HFC12CT006", "A磨减速机油池油温");
        map.put("C1.PITOPI.N5DCS.50HFC13AA001XG01", "A磨石子煤斗一次关断门全开");
        map.put("C1.PITOPI.N5DCS.50HFC13AA001XG02", "A磨石子煤斗一次关断门全关");
        map.put("C1.PITOPI.N5DCS.50HFC13AA002XG01", "A磨石子煤斗二次关断门全开");
        map.put("C1.PITOPI.N5DCS.50HFC13AA002XG02", "A磨石子煤斗二次关断门全关");
        map.put("C1.PITOPI.N5DCS.50HFC13CL301-H", "A磨石子煤斗料位高");
        map.put("C1.PITOPI.N5DCS.50HFE10AA001XG01", "A磨煤机一次冷风气动插板门全开");
        map.put("C1.PITOPI.N5DCS.50HFE10AA001XG02", "A磨煤机一次冷风气动插板门全关");
        map.put("C1.PITOPI.N5DCS.50HFE10AA001XG05", "A磨煤机一次冷风气动插板门远方");
        map.put("C1.PITOPI.N5DCS.50HFE10AA001XT01", "A磨煤机一次冷风气动门开指令");
        map.put("C1.PITOPI.N5DCS.50HFE10AA001XT02", "A磨煤机一次冷风气动门关指令");
        map.put("C1.PITOPI.N5DCS.50HFE10AA002XG01", "A磨煤机一次热风气动插板门全开");
        map.put("C1.PITOPI.N5DCS.50HFE10AA002XG02", "A磨煤机一次热风气动插板门全关");
        map.put("C1.PITOPI.N5DCS.50HFE10AA002XG05", "A磨煤机一次热风气动插板门远方");
        map.put("C1.PITOPI.N5DCS.50HFE10AA002XT01", "A磨煤机一次热风气动门开指令");
        map.put("C1.PITOPI.N5DCS.50HFE10AA002XT02", "A磨煤机一次热风气动门关指令");
        map.put("C1.PITOPI.N5DCS.50HFE10AA101XC01", "A磨煤机一次冷风气动调节门指令");
        map.put("C1.PITOPI.N5DCS.50HFE10AA101XQ01", "A磨煤机一次冷风气动调节门反馈");
        map.put("C1.PITOPI.N5DCS.50HFE10AA102XC01", "A磨煤机一次热风气动调节门指令");
        map.put("C1.PITOPI.N5DCS.50HFE10AA102XQ01", "A磨煤机一次热风气动调节门反馈");
        map.put("C1.PITOPI.N5DCS.50HFE10CF001", "A磨煤机混合一次风流量1");
        map.put("C1.PITOPI.N5DCS.50HFE10CF002", "A磨煤机混合一次风流量2");
        map.put("C1.PITOPI.N5DCS.50HFE10CP001", "A磨煤机混合一次风压力1");
        map.put("C1.PITOPI.N5DCS.50HFE10CP002", "A磨煤机混合一次风压力2");
        map.put("C1.PITOPI.N5DCS.50HFE10CT001", "A磨煤机混合一次风温度1");
        map.put("C1.PITOPI.N5DCS.50HFE10CT002", "A磨煤机混合一次风温度2");
        map.put("C1.PITOPI.N5DCS.50HFW10AA002XG01", "A磨煤机密封风电动圆风门全开");
        map.put("C1.PITOPI.N5DCS.50HFW10AA002XG02", "A磨煤机密封风电动圆风门全关");
        map.put("C1.PITOPI.N5DCS.50HFW10AA002XG05", "A磨煤机密封风电动圆风门远控");
        map.put("C1.PITOPI.N5DCS.50HFW10AA002XT01", "A磨煤机密封风电动门开指令");
        map.put("C1.PITOPI.N5DCS.50HFW10AA002XT02", "A磨煤机密封风电动门关指令");
        map.put("C1.PITOPI.N5DCS.50HFW10AA002XW01", "A磨煤机密封风电动圆风门故障");
        map.put("C1.PITOPI.N5DCS.50HFW10AA004XG01", "A给煤机密封风管路电动门全开");
        map.put("C1.PITOPI.N5DCS.50HFW10AA004XG02", "A给煤机密封风管路电动门全关");
        map.put("C1.PITOPI.N5DCS.50HFW10AA004XG05", "A给煤机密封风管路电动门远控");
        map.put("C1.PITOPI.N5DCS.50HFW10AA004XT01", "A给煤机密封风管路电动门开指令");
        map.put("C1.PITOPI.N5DCS.50HFW10AA004XT02", "A给煤机密封风管路电动门关指令");
        map.put("C1.PITOPI.N5DCS.50HFW10AA004XW01", "A给煤机密封风管路电动门故障");
        map.put("C1.PITOPI.N5DCS.50HFW10CP001", "A磨密封风与一次风差压1");
        map.put("C1.PITOPI.N5DCS.50HFW10CP002", "A磨分离器密封风与一次风差压");
        map.put("C1.PITOPI.N5DCS.50HFW10CP003", "A磨密封风与一次风差压2");
        map.put("C1.PITOPI.N5DCS.50HFW10CP004", "A磨煤机密封风压力");
        map.put("C1.PITOPI.N5DCS.50HFW12CP001", "密封风机出口母管压力1");
        map.put("C1.PITOPI.N5DCS.50HFW12CP002", "密封风机出口母管压力2");
        map.put("C1.PITOPI.N5DCS.50HHE10AA001XG01", "A磨煤机出口煤粉管道气动门1全开");
        map.put("C1.PITOPI.N5DCS.50HHE10AA001XG02", "A磨煤机出口煤粉管道气动门1全关");
        map.put("C1.PITOPI.N5DCS.50HHE10AA001XG05", "A磨煤机出口煤粉管道气动门远程");
        map.put("C1.PITOPI.N5DCS.50HHE10AA001XT01", "A磨煤机出口煤粉管气动门1开指令");
        map.put("C1.PITOPI.N5DCS.50HHE10AA001XT02", "A磨煤机出口煤粉管气动门1关指令");
        map.put("C1.PITOPI.N5DCS.50HHE10AA002XG01", "A磨煤机出口煤粉管道气动门2全开");
        map.put("C1.PITOPI.N5DCS.50HHE10AA002XG02", "A磨煤机出口煤粉管道气动门2全关");
        map.put("C1.PITOPI.N5DCS.50HHE10AA002XT01", "A磨煤机出口煤粉管气动门2开指令");
        map.put("C1.PITOPI.N5DCS.50HHE10AA002XT02", "A磨煤机出口煤粉管气动门2关指令");
        map.put("C1.PITOPI.N5DCS.50HHE10AA003XG01", "A磨煤机出口煤粉管道气动门3全开");
        map.put("C1.PITOPI.N5DCS.50HHE10AA003XG02", "A磨煤机出口煤粉管道气动门3全关");
        map.put("C1.PITOPI.N5DCS.50HHE10AA003XT01", "A磨煤机出口煤粉管气动门3开指令");
        map.put("C1.PITOPI.N5DCS.50HHE10AA003XT02", "A磨煤机出口煤粉管气动门3关指令");
        map.put("C1.PITOPI.N5DCS.50HHE10AA004XG01", "A磨煤机出口煤粉管道气动门4全开");
        map.put("C1.PITOPI.N5DCS.50HHE10AA004XG02", "A磨煤机出口煤粉管道气动门4全关");
        map.put("C1.PITOPI.N5DCS.50HHE10AA004XT01", "A磨煤机出口煤粉管气动门4开指令");
        map.put("C1.PITOPI.N5DCS.50HHE10AA004XT02", "A磨煤机出口煤粉管气动门4关指令");
        map.put("C1.PITOPI.N5DCS.50HHE10CD001", "A1送粉管道粉尘浓度");
        map.put("C1.PITOPI.N5DCS.50HHE10CD002", "A2送粉管道粉尘浓度");
        map.put("C1.PITOPI.N5DCS.50HHE10CD003", "A3送粉管道粉尘浓度");
        map.put("C1.PITOPI.N5DCS.50HHE10CD004", "A4送粉管道粉尘浓度");
        map.put("C1.PITOPI.N5DCS.50HHE10CP001", "A磨煤机出口压力1");
        map.put("C1.PITOPI.N5DCS.50HHE10CP002", "A磨煤机出口压力2");
        map.put("C1.PITOPI.N5DCS.50HHE10CP101", "A1送粉管道粉尘流动速度");
        map.put("C1.PITOPI.N5DCS.50HHE10CP102", "A2送粉管道粉尘流动速度");
        map.put("C1.PITOPI.N5DCS.50HHE10CP103", "A3送粉管道粉尘流动速度");
        map.put("C1.PITOPI.N5DCS.50HHE10CP104", "A4送粉管道粉尘流动速度");
        map.put("C1.PITOPI.N5DCS.50HHE10CT001", "A磨出口送粉管道风粉温度1");
        map.put("C1.PITOPI.N5DCS.50HHE10CT002", "A磨出口送粉管道风粉温度2");
        map.put("C1.PITOPI.N5DCS.50HHE10CT003", "A磨出口送粉管道风粉温度3");
        map.put("C1.PITOPI.N5DCS.50HHE10CT004", "A磨出口送粉管道风粉温度4");
        map.put("C1.PITOPI.N5DCS.50LBG60AA021XG01", "A磨煤机电动门全开");
        map.put("C1.PITOPI.N5DCS.50LBG60AA021XG02", "A磨煤机电动门全关");
        map.put("C1.PITOPI.N5DCS.50LBG60AA021XG05", "A磨煤机电动门远程方式");
        map.put("C1.PITOPI.N5DCS.50LBG60AA021XT01", "A磨煤机灭火蒸汽电动门打开指令");
        map.put("C1.PITOPI.N5DCS.50LBG60AA021XT02", "A磨煤机灭火蒸汽电动门关闭指令");
        map.put("C1.PITOPI.N5DCS.50LBG60AA021XW01", "A磨煤机电动门故障");
        map.put("C1.PITOPI.N5DCS.50PGB62AA101XC01", "A磨润滑油冷却水出口气动阀指令");
        map.put("C1.PITOPI.N5DCS.50PGB62AA101XQ01", "A磨润滑油冷却水出口气动阀反馈");
        map.put("C1.PITOPI.N5DCS.51HBK10CP013", "炉膛与A磨煤机出口差压");
        map.put("C1.PITOPI.N5DCS.54CU003", "#5炉负荷");
        map.put("C1.PITOPI.N5DCS.54CU003A", "锅炉负荷");
        map.put("C1.PITOPI.N5DCS.MILLAINLTEM", "A磨煤机混合一次风温度");
        map.put("C1.PITOPI.N5DCS.MILLAOUTLTEM", "A磨旋转分离器风粉混合物温度");
        map.put("C1.PITOPI.N5DCS.MILLAPAFLOW", "A磨煤机混合一次风流量");
        map.put("C1.PITOPI.N5DCS.MILLAPAFLOW1", "A磨煤机混合一次风流量1");
        map.put("C1.PITOPI.N5DCS.MILLAPAFLOW2", "A磨煤机混合一次风流量2");
        map.put("C1.PITOPI.N5DCS.MILLAINLOUTPRSDEV", "A磨一次风进出口压差");
        map.put("C1.PITOPI.N5DCS.MILLAINLPRS", "A磨入口一次风压力");
    }

    private Connection connection;

    @Before
    public void createConnection() throws Exception {
        String jdbcUrl = "jdbc:TAOS-RS://192.168.11.138:6041/small_mmj?user=root&password=taosdata";
        Properties connProps = new Properties();
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_CHARSET, "UTF-8");
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_LOCALE, "en_US.UTF-8");
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_TIME_ZONE, "UTC-8");
        this.connection = DriverManager.getConnection(jdbcUrl, connProps);
        log.info("创建连接：{}", Objects.nonNull(connection));
    }

    /**
     * 创建超级表s
     *
     * @throws SQLException
     */
    @Test
    public void createSTable() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            boolean success = stmt.execute(CREATE_SUPER_TABLE_SQL);
            log.info("创建超级表{}", success);
        } catch (Exception exception) {
            log.error("创建超级表失败", exception);
        }
    }

    /**
     * 插入子表数据
     *
     * @throws Exception
     */
    @Test
    public void insertFileData() throws Exception {
        String file = "D:\\磨煤机数据\\C1.PITOPI.N5DCS.50DPU01DO018.csv";
        insertMMJData(file);
    }

    @Test
    public void insertAllFileData() throws InterruptedException {
        String directory = "D:\\磨煤机数据";
        Collection<File> files = FileUtils.listFiles(new File(directory), null, false);
        List<File> errorFiles = Lists.newArrayList();
        for (File file : files) {
            log.info("插入文件{}数据至tdEngine", file.getName());
            try {
                insertMMJData(file.getPath());
            } catch (Exception e) {
                log.info("文件{}插入失败", file.getName(), e);
                errorFiles.add(file);
            }
        }
        log.info("总共插入文件的数量：{}, 失败的文件如下：", files.size());
        for (File file : errorFiles) {
            log.info(file.getName());
        }
    }


    @Test
    public void covertToInfluxdb() {
        String directory = "C:\\Users\\lv.yi\\Desktop\\磨煤机数据";
        String target = "C:\\Users\\lv.yi\\Desktop\\influx.txt";
        File file = new File(target);
        if (file.delete()) {
            log.info("文件已删除");
        }

        try (RandomAccessFile copy = cn.hutool.core.io.FileUtil.createRandomAccessFile(file, FileMode.rws)) {
            copy.write("# DML\n".getBytes(StandardCharsets.UTF_8));
            copy.write("# CONTEXT-DATABASE: ikas\n".getBytes(StandardCharsets.UTF_8));
            copy.write("# CONTEXT-RETENTION-POLICY: oneday\n".getBytes(StandardCharsets.UTF_8));
            copy.write("\n".getBytes(StandardCharsets.UTF_8));

            mappingData(directory, line -> {
                try {
                    copy.write(line.getBytes(StandardCharsets.UTF_8));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 转化数据
     *
     * @param directory 目录
     * @param consumer  数据接收器
     * @author ly
     */
    private static void mappingData(String directory, Consumer<String> consumer) {
        MutableInt counter = new MutableInt();
        FileUtils.listFiles(new File(directory), null, false).forEach(f -> {
            String name = f.getName().split("\\.csv")[0];
            String cnName = map.get(name);

            // tableName,tags field timestamp
            String tags = String.format("mete_name=%s,cn_name=%s,mete_cn_name=%s", name, cnName, name + cnName);
            String format = String.format("meters,%s value=%s %s\n", tags, "%s", "%s");

            BufferedReader reader = cn.hutool.core.io.FileUtil.getUtf8Reader(f);

            List<String> cache = new ArrayList<>();
            MutableInt idx = new MutableInt();
            reader.lines().skip(1).forEach(line -> {
                String[] split = line.split(",");
                cache.add(String.format(format, split[1], split[0]));

                if (idx.getAndIncrement() >= 100000) {
                    consumer.accept(StrUtil.join("", cache));
                    cache.clear();
                    idx.setValue(0);
                }
            });

            if (!cache.isEmpty()) {
                consumer.accept(StrUtil.join("", cache));
            }

            IoUtil.close(reader);

            log.info("第{}个文件{}数据已操作完成", counter.incrementAndGet(), f.getName());
        });
    }

    //    @After
    public void closeConnection() throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }

    /**
     * 解析csv文件
     *
     * @param filePath
     * @return
     */
    private List<MMJData> parseCSVFile(String filePath) throws IOException {
        CSVFormat format = CSVFormat.DEFAULT.withHeader();
        File file = IOUtil.getFile(filePath);
        String datasetEencoding = IOUtil.codeString(filePath);
        Reader reader = IOUtil.getReader(file, datasetEencoding);
        List<MMJData> datas = Lists.newArrayList();

        try {
            CSVParser csvParser = new CSVParser(reader, format);
            List<CSVRecord> records = csvParser.getRecords();
            datas = records.stream().map(record -> {
                return MMJData.builder().time(Long.parseLong(record.get("time"))).value(Double.valueOf(record.get("value"))).build();
            }).collect(Collectors.toList());

        } finally {
            reader.close();
        }
        return datas;
    }

    /**
     * 插入数据
     */
    private void insertMMJData(String path) throws Exception {
        String tableName = FileUtil.getFileNameWithoutExtension(path);
        List<MMJData> datas = parseCSVFile(path);
        // 一次性插入20000记录
        try (Statement stmt = connection.createStatement()) {
            String cnName = (Objects.isNull(map.get(tableName))) ? tableName : tableName + "_" + map.get(tableName);
            String createSql = String.format(CREATE_TABLE_SQL, tableName, tableName, cnName);
            stmt.executeUpdate(createSql);
            log.info("创建子表 [{}] 成功", tableName);
        }
        List<List<MMJData>> parts = Lists.partition(datas, 20000);
        for (List<MMJData> list : parts) {
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < list.size(); i++) {
                MMJData mmjData = list.get(i);
                if (i == 0) {
                    sb.append(String.format(Locale.ENGLISH, INSERT_SQL, tableName, mmjData.getTime(), mmjData.getValue()));
                } else {
                    sb.append(String.format(INSERT_SQL_APPEND, mmjData.getTime(), mmjData.getValue()));
                }
            }
            try (Statement stmt = connection.createStatement()) {
                int rowCount = stmt.executeUpdate(sb.toString());
                log.info("成功插入{}条记录", rowCount);
            }
        }
        log.info("插入子表{}成功，总数量:{}", tableName, datas.size());
    }
}
