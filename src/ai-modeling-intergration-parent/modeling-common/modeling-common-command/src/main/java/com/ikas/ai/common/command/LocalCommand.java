package com.ikas.ai.common.command;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/11/1 10:04
 * @version: V1.0
 */
public class LocalCommand {
    private static final String EXTRACT_7Z_FILE_COMMAND_TEMPLATE = "7za x %s -o%s";
    private static final String EXTRACT_ZIP_FILE_COMMAND_TEMPLATE = "unzip -o -q %s -d %s";
    private static final String EXTRACT_RAR_FILE_COMMAND_TEMPLATE = "unrar -x %s %s";

    public static void extractFile(String source, String target) throws IOException {
        String extractCommand;
        switch (getFileExt(source).toUpperCase()) {
            case "7Z":
                extractCommand = String.format(EXTRACT_7Z_FILE_COMMAND_TEMPLATE, source, target);
                break;
            case "ZIP":
                extractCommand = String.format(EXTRACT_ZIP_FILE_COMMAND_TEMPLATE, source, target);
                break;
            case "RAR":
                extractCommand = String.format(EXTRACT_RAR_FILE_COMMAND_TEMPLATE, source, target);
                break;
            default:
                throw new RuntimeException("不支持的类型：" + source);
        }
        if (extractCommand != null) {
            CommandResult result = CommandUtil.execLocalCommand(extractCommand);
            CommandUtil.validResult(result);
        }
    }

    private static String getFileExt(String source) {
        Path path = Paths.get(source);
        String fileName = path.getFileName().toString();
        int idx = fileName.lastIndexOf('.');
        if (idx > 0 && idx < fileName.length() - 1) {
            return fileName.substring(idx + 1);
        }
        return "";
    }
}
