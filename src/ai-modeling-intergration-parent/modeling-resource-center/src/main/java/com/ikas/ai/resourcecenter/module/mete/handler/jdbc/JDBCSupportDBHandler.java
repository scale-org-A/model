package com.ikas.ai.resourcecenter.module.mete.handler.jdbc;

import org.springframework.stereotype.Component;


/**
 * @desc: JDBC Handler
 * @author: wx
 * @date: 2023/8/3 9:59
 * @version: V1.0
 */
@Component
public class JDBCSupportDBHandler extends AbstractDBHandler {

    @Override
    public String support() {
        return "JDBC";
    }
}
