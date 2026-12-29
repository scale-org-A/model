package com.ikas.ai.server.udp;

import java.io.*;
import java.net.*;

public class UDPSender {


    public static void main(String[] args) {
        sendMsg("684642303031382A0014303030300001170B1B13091800140028000A0006F21668464230303138E60018303030300001170B1B1309183DB851EB3E19999A3CF5C28F4116");
    }

    public static void sendMsg(String data){
        // 目标IP地址和端口号
        String targetIp = "192.168.28.10";
        int targetPort = 10009;

        try {
            // 创建DatagramSocket对象
            DatagramSocket socket = new DatagramSocket();

            // 将数据转换为字节数组
            byte[] buffer = hexStringToByteArray(data);

            // 获取目标IP地址
            InetAddress address = InetAddress.getByName(targetIp);

            // 创建DatagramPacket对象
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length, address, targetPort);

            // 发送数据包
            socket.send(packet);

            // 关闭DatagramSocket
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        System.out.println("数据发送完成....");
    }

    public static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }

}
