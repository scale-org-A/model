package com.ikas.ai.common.command;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/24 15:32
 * @version: V1.0
 */
public class CommandServer {

    private String host;
    private int port;
    private String username;
    private String password;

    public CommandServer() {
    }

    public CommandServer(String host, int port, String username, String password) {
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
