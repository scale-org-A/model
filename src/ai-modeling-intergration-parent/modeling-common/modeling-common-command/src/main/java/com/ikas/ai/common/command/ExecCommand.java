package com.ikas.ai.common.command;

import java.util.List;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/24 15:00
 * @version: V1.0
 */
public class ExecCommand {

    private List<Command> commands;
    private List<CommandServer> servers;
    private String connFlag;

    public List<Command> getCommands() {
        return commands;
    }

    public void setCommands(List<Command> commands) {
        this.commands = commands;
    }

    public List<CommandServer> getServers() {
        return servers;
    }

    public void setServers(List<CommandServer> servers) {
        this.servers = servers;
    }

    public String getConnFlag() {
        return connFlag;
    }

    public void setConnFlag(String connFlag) {
        this.connFlag = connFlag;
    }
}
