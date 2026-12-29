package com.ikas.ai.common.command;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/24 15:13
 * @version: V1.0
 */
public class CommandResult {

    private int code = -1;
    private String result;
    private String error;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public boolean ok() {
        return code == 0;
    }

    @Override
    public String toString() {
        return "CommandResult{" +
                "code=" + code +
                ", result='" + result + '\'' +
                ", error='" + error + '\'' +
                '}';
    }
}
