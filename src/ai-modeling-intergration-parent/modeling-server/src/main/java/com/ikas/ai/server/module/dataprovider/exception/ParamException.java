package com.ikas.ai.server.module.dataprovider.exception;


import com.ikas.ai.exception.BusinessException;

public class ParamException extends BusinessException {

    public ParamException(String message) {
        super(message);
    }

    public ParamException(String message, int errCode) {
        super(message);
    }

    public ParamException(String message, Throwable cause) {
        super(message, cause);
    }

}
