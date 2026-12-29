package com.ikas.ai.common.command;

import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/24 15:12
 * @version: V1.0
 */
public class CommandUtil {
    public static Map<Object, List<Process>> FLAG_PROCESS = new ConcurrentHashMap<>();
    public static Map<Object, List<ChannelExec>> FLAG_CONN = new ConcurrentHashMap<>();

    public static List<CommandResult> execCommand(ExecCommand exec) throws IOException {
        List<Command> commands = exec.getCommands();
        if (commands == null || commands.isEmpty()) {
            throw new RuntimeException("命令执行异常：命令不能为空");
        }
        List<CommandServer> servers = exec.getServers();
        Map<String, CommandServer> serverMap = new HashMap<>();
        if (servers != null && servers.size() > 0) {
            servers.forEach(i -> serverMap.put(i.getHost(), i));
        }

        try {
            List<CommandResult> data = new ArrayList<>(commands.size());
            for (Command command : commands) {
                CommandResult result = CommandUtil.execCommand(command, serverMap.get(command.getServer()), exec.getConnFlag());
                validResult(result);
                data.add(result);
            }
            return data;
        } catch (Exception e) {
            throw new RuntimeException("命令执行异常", e);
        }
    }

    public static CommandResult execCommand(Command command, CommandServer server) throws IOException {
        return execCommand(command, server, null, s -> {});
    }

    public static CommandResult execCommand(Command command, CommandServer server, Object connFlag) throws IOException {
        return execCommand(command, server, connFlag, s -> {});
    }

    public static CommandResult execCommand(Command command, CommandServer server, Object connFlag, Consumer<String> consumer) throws IOException {
        if (CommandTypeEnum.LOCAL == command.getType()) {
            return execLocalCommand(command.getCommand(), connFlag, consumer);
        } else if (server != null) {
            return execRemoteCommand(server.getHost(), server.getPort(), server.getUsername(), server.getPassword(), command.getCommand(), connFlag, consumer);
        }
        throw new RuntimeException("命令执行失败，请检查传入数据");
    }

    public static CommandResult execLocalCommand(String command) throws IOException {
        return execLocalCommand(command, null, s -> {});
    }

    public static CommandResult execLocalCommand(String command, Object connFlag) throws IOException {
        return execLocalCommand(command, connFlag, s -> {});
    }

    public static CommandResult execLocalCommand(String command, Consumer<String> consumer) throws IOException {
        return execLocalCommand(command, null, consumer);
    }

    public static CommandResult execLocalCommand(String command, Object connFlag, Consumer<String> consumer) throws IOException {
        CommandResult data = new CommandResult();
        Process proc = Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", command});
        if (connFlag != null) {
            List<Process> processes = FLAG_PROCESS.computeIfAbsent(connFlag, k -> new CopyOnWriteArrayList<>());
            processes.add(proc);
        }
        try (InputStream is = proc.getInputStream(); InputStream errIs = proc.getErrorStream()) {
            data.setResult(consumeInputStream(is, consumer));
            data.setError(consumeInputStream(errIs));
        } finally {
            if (connFlag != null) {
                List<Process> processes = FLAG_PROCESS.computeIfAbsent(connFlag, k -> new CopyOnWriteArrayList<>());
                processes.remove(proc);
            }
        }
        return data;
    }

    public static CommandResult execRemoteCommand(String ip, int port, String user, String pwd, String command) throws IOException {
        return execRemoteCommand(ip, port, user, pwd, command, null, s -> {});
    }

    public static CommandResult execRemoteCommand(String ip, int port, String user, String pwd, String command, Object connFlag) throws IOException {
        return execRemoteCommand(ip, port, user, pwd, command, connFlag, s -> {});
    }

    public static CommandResult execRemoteCommand(CommandServer server, String command) throws IOException {
        return execRemoteCommand(server.getHost(), server.getPort(), server.getUsername(), server.getPassword(), command, null, s -> {});
    }

    public static CommandResult execRemoteCommand(CommandServer server, String command, Object connFlag) throws IOException {
        return execRemoteCommand(server.getHost(), server.getPort(), server.getUsername(), server.getPassword(), command, connFlag, s -> {});
    }

    public static CommandResult execRemoteCommand(CommandServer server, String command, Object connFlag, Consumer<String> consumer) throws IOException {
        return execRemoteCommand(server.getHost(), server.getPort(), server.getUsername(), server.getPassword(), command, connFlag, consumer);
    }

    public static CommandResult execRemoteCommand(String ip, int port, String user, String pwd, String command, Object connFlag, Consumer<String> consumer) throws IOException {
        JSch jSch = new JSch();
        Session session = null;
        ChannelExec exec = null;
        try {
            // 获取session
            session = jSch.getSession(user, ip, port);
            session.setConfig("StrictHostKeyChecking", "no");
            if (pwd != null && !pwd.isEmpty()) {
                session.setPassword(pwd);
            }
            session.connect();

            exec = (ChannelExec) session.openChannel("exec");
            exec.setCommand(command);
            exec.setInputStream(null);
            exec.setErrStream(System.err);
            exec.connect();

            if (connFlag != null) {
                List<ChannelExec> processes = FLAG_CONN.computeIfAbsent(connFlag, k -> new CopyOnWriteArrayList<>());
                processes.add(exec);
            }

            // 消费所有输入流，必须在exec之后
            CommandResult data = new CommandResult();
            try (InputStream is = exec.getInputStream(); InputStream errIs = exec.getErrStream()) {
                data.setResult(consumeInputStream(is, consumer));
                data.setError(consumeInputStream(errIs));
            }
            data.setCode(exec.getExitStatus());
            return data;
        } catch (Exception e) {
            throw new RemoteException("远程命令执行异常", e);
        } finally {
            if (exec != null) exec.disconnect();
            if (session != null) session.disconnect();
            if (connFlag != null) {
                List<ChannelExec> processes = FLAG_CONN.computeIfAbsent(connFlag, k -> new CopyOnWriteArrayList<>());
                processes.remove(exec);
            }
        }
    }

    public static void validResult(CommandResult result) {
        if (result == null) return;
        String errMsg = result.getError();
        if (errMsg != null && !errMsg.isEmpty()) {
            throw new RuntimeException(errMsg);
        }
    }

    public static void interrupt(Object connFlag) {
        List<Process> processList = FLAG_PROCESS.remove(connFlag);
        if (processList != null) {
            processList.forEach(Process::destroyForcibly);
        }
        List<ChannelExec> channelExecs = FLAG_CONN.remove(connFlag);
        if (channelExecs != null) {
            channelExecs.forEach(Channel::disconnect);
        }
    }

    private static String consumeInputStream(InputStream is) throws IOException {
        return consumeInputStream(is, s -> {});
    }

    private static String consumeInputStream(InputStream is, Consumer<String> consumer) throws IOException {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            String s;
            StringBuilder sb = new StringBuilder();
            while ((s = br.readLine()) != null) {
                System.out.println(s);
                sb.append(s).append("\r\n");
                consumer.accept(s);
            }
            return sb.toString();
        }
    }

}
