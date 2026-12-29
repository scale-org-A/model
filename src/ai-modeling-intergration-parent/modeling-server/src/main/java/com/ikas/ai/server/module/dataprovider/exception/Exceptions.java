package com.ikas.ai.server.module.dataprovider.exception;

import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.MessageResolver;

import java.lang.reflect.Constructor;

@SuppressWarnings("all")
public class Exceptions {

    public static void msg(String msg, String... code) {
        tr(BusinessException.class, msg, code);
    }

    public static void base(String msg) {
        throw new BusinessException(msg);
    }

    public static void notFound(String... msg) {
        tr(NotFoundException.class, "base.not.exists", msg);
    }

    public static void exists(String... msg) {
        tr(ParamException.class, "base.not.exists", msg);
    }

    public static void e(Exception e) {
        throw new RuntimeException(e);
    }

    public static void tr(Class<? extends BusinessException> clz, String messageCode, String... codes) throws RuntimeException {
        BusinessException throwable;
        try {
            String message = MessageResolver.getMessages(messageCode, (Object[]) codes);
            Constructor<? extends BusinessException> constructor = clz.getConstructor(String.class);
            throwable = constructor.newInstance(message);
        } catch (Exception e) {
            throwable = new BusinessException(messageCode);
        }
        throw throwable;
    }


}
