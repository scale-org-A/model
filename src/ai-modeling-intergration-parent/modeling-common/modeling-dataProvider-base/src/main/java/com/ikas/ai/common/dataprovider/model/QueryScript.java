
package com.ikas.ai.common.dataprovider.model;

import com.alibaba.fastjson.JSON;
import com.ikas.ai.common.dataprovider.enums.ScriptType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryScript implements Serializable {

    private Long sourceId;

    private Long viewId;

    private boolean test;

    private ScriptType scriptType;

    private String script;

    private List<ScriptVariable> variables;

    private Map<String, Column> schema;

    public String toQueryKey() {
        return 'Q' + DigestUtils.md5Hex(JSON.toJSONString(this));
    }

}