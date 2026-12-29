package com.ikas.ai.server.module.dataprovider.exception;


public class NotAllowedException extends RuntimeException {
    public NotAllowedException(String message) {
        super(message);
    }

    public NotAllowedException(String message, int errCode) {
        super(message);
    }

    public NotAllowedException() {
        super();
    }

}
