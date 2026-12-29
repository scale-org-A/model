package com.ikas.ai.server.module.dataprovider.exception;


import com.ikas.ai.exception.BusinessException;

public class NotFoundException extends BusinessException {

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String message, int errCode) {
        super(message);
    }


}
