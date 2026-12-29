package com.ikas.ai.common.dataprovider.freemarker;

import freemarker.cache.TemplateLoader;
import org.apache.commons.collections4.map.LRUMap;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.Collections;
import java.util.Map;

public class StringTemplateLoader implements TemplateLoader {

    public static final Map<String, String> SCRIPT_MAP = Collections.synchronizedMap(new LRUMap<>(1000));

    @Override
    public Object findTemplateSource(String name) throws IOException {
        return SCRIPT_MAP.get(name);
    }

    @Override
    public long getLastModified(Object templateSource) {
        return 0;
    }

    @Override
    public Reader getReader(Object templateSource, String encoding) throws IOException {
        return new StringReader(templateSource.toString());
    }

    @Override
    public void closeTemplateSource(Object templateSource) throws IOException {

    }
}
