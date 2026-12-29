package com.ikas.ai.common.command;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/24 15:28
 * @version: V1.0
 */
public class Command {

    /**
     * 执行的命令
     */
    private String command;

    /**
     * 命令类型
     */
    private CommandTypeEnum type;

    /**
     * 执行命令的服务器地址（本地命令为空）
     */
    private String server;

    public Command() {
    }

    public Command(String command) {
        this.command = command;
        this.type = CommandTypeEnum.LOCAL;
    }

    public Command(String command, String server) {
        this.command = command;
        this.type = CommandTypeEnum.REMOTE;
        this.server = server;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public CommandTypeEnum getType() {
        return type;
    }

    public void setType(CommandTypeEnum type) {
        this.type = type;
    }

    public String getServer() {
        return server;
    }

    public void setServer(String server) {
        this.server = server;
    }
}
