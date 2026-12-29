package com.ikas.ai.common.dataprovider.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.springframework.util.CollectionUtils;

public class Dataframes implements Serializable {
    private final String key;
    List<Dataframe> dataframes;

    private Dataframes(String key) {
        this.key = "DB" + key;
        this.dataframes = new ArrayList();
    }

    public static Dataframes of(String key, Dataframe... dataframes) {
        Dataframes df = new Dataframes(key);
        if (dataframes != null) {
            Dataframe[] var3 = dataframes;
            int var4 = dataframes.length;

            for(int var5 = 0; var5 < var4; ++var5) {
                Dataframe dataframe = var3[var5];
                df.getDataframes().add(dataframe);
            }
        }

        return df;
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(this.dataframes);
    }

    public void add(Dataframe df) {
        this.dataframes.add(df);
    }

    public String getKey() {
        return this.key;
    }

    public List<Dataframe> getDataframes() {
        return this.dataframes;
    }

    public void setDataframes(List<Dataframe> dataframes) {
        this.dataframes = dataframes;
    }

    public int size() {
        return this.dataframes.size();
    }
}
