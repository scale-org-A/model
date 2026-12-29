package com.ikas.ai.server.udp;

import io.netty.buffer.ByteBufUtil;
import lombok.extern.slf4j.Slf4j;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

@Slf4j
public class UDPReceiver {
    public static void main(String[] args) {
//        ReceiverMsg();
        ReceiverNewMsg();
    }


    private static void ReceiverNewMsg(){
        //目标地址及端口
        String targetIp = "192.168.28.66";
        int targetPort = 10123;
        DatagramSocket socket = null;
        try {
            socket = new DatagramSocket(10009); // 绑定到端口8888
            System.out.println("UDP接收器已启动，等待接收数据...");

            byte[] buffer = new byte[1024];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            while (true) {
                socket.receive(packet); // 接收数据包
                InetAddress address = packet.getAddress(); // 获取发送方的IP地址
                int port = packet.getPort(); // 获取发送方的端口号

                //byte[] data = packet.getData();
                //String hexDump = ByteBufUtil.hexDump(data, 0, data.length);
                //hexDump = hexDump.replaceAll("0+$", "");

                // 解析数据包中的数据
                String hexDump = hexDump(packet, buffer);
                log.info("收到来自 " + address + " 端口 " + port + " 的数据： " + hexDump);

                String str = hexDump.substring(14, 16);
                if(str.equals("00") || str.equals("05")){
                    // 将数据转换为字节数组
                    byte[] buffer1 = UDPSender.hexStringToByteArray(hexDump);

                    // 获取目标IP地址
                    InetAddress address1 = InetAddress.getByName(targetIp);

                    // 创建DatagramPacket对象
                    DatagramPacket packet1 = new DatagramPacket(buffer1, buffer1.length, address1, targetPort);

                    socket.send(packet1);

                    System.out.println("数据包["+hexDump+"]发送完成....");
                } else {
                    switch (str.toLowerCase()){
                        case "ea":
                            //解析数据 气象数据
                            DataParser.parseData(hexDump);
                            break;
                        case "2a":
                            //检查报文是否带了位移类型报文数据
                            if(hexDump.indexOf("1668") != -1){
                                int index = hexDump.indexOf("1668");
                                String str1 = hexDump.substring(0, index + 2);
                                //塔杆倾斜数据
                                TowerTiltDataParser.parseData(str1);
                                String str2 = hexDump.substring(index + 2);
                                //位移数据
                                MoveDataParser.parseData(str2);
                            } else {
                                //塔杆倾斜数据
                                TowerTiltDataParser.parseData(hexDump);
                            }
                            break;
                        case "e6":
                            //位移数据
                            MoveDataParser.parseData(hexDump);
                            break;
                    }
                    System.out.println("=========================================================================");
                    //回复状态码
                    hexDump = "0x00.0x00";
                    // 将数据转换为字节数组
                    byte[] buffer2 = hexDump.getBytes("UTF-8");

                    // 获取目标IP地址
                    InetAddress address2 = InetAddress.getByName(targetIp);

                    // 创建DatagramPacket对象
                    DatagramPacket packet2 = new DatagramPacket(buffer2, buffer2.length, address2, targetPort);

                    socket.send(packet2);

                    System.out.println("数据包["+hexDump+"]发送完成....");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if(socket != null){
                socket.close();
            }
        }
    }

    //转成16进制数据
    public static String hexDump(DatagramPacket packet, byte[] buffer){
        // 将字节数组转换为16进制字符串
        StringBuilder hexString = new StringBuilder();
        for (int i = 0; i < packet.getLength(); i++) {
            String hex = Integer.toHexString(buffer[i] & 0xFF);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        // 解析16进制字符串中的数据
        String hexDump = hexString.toString();
        hexDump = hexDump.replaceAll("0+$", "");
        return hexDump;
    }

    private static void ReceiverMsg(){
        try {
            DatagramSocket socket = new DatagramSocket(10008); // 绑定到端口8888
            System.out.println("UDP接收器已启动，等待接收数据...");

            byte[] buffer = new byte[1024];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            while (true) {
                socket.receive(packet); // 接收数据包
                InetAddress address = packet.getAddress(); // 获取发送方的IP地址
                int port = packet.getPort(); // 获取发送方的端口号
                byte[] data = packet.getData();
                String hexDump = ByteBufUtil.hexDump(data, 0, data.length);
                hexDump = hexDump.replaceAll("0+$", "");
                System.out.println("收到来自 " + address + " 端口 " + port + " 的数据： " + hexDump);

                UDPSender.sendMsg(hexDump);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
