
package com.ikas.ai.common.dataprovider.jdbc.script;

import com.alibaba.fastjson.JSON;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Data
public class StructScript {

    private String[] table;

    private String columns;

    private List<TableJoin> joins;

    public static StructScript ofScript(String script) {
        if (StringUtils.isBlank(script)) {
            return null;
        }
        return JSON.parseObject(script, StructScript.class);
    }
}
