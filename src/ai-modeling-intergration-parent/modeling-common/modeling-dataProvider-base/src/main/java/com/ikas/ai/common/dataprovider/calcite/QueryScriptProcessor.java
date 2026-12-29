package com.ikas.ai.common.dataprovider.calcite;

import com.ikas.ai.common.dataprovider.model.QueryScript;

public interface QueryScriptProcessor {

    QueryScriptProcessResult process(QueryScript queryScript);

}