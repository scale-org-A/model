package com.ikas.ai.common.model.base;

import java.io.Serializable;

public class IdName<I extends Serializable, N extends Serializable> implements Serializable {
    private static final long serialVersionUID = 1L;

    private I id;
    private N name;

    public I getId() {
        return id;
    }

    public void setId(I id) {
        this.id = id;
    }

    public N getName() {
        return name;
    }

    public void setName(N name) {
        this.name = name;
    }

    public static <I extends Serializable, N extends Serializable> IdName<I, N> empty() {
        return new IdName();
    }

    public static <I extends Serializable, N extends Serializable> IdName<I, N> of(I id, N name) {
        return new IdName<>(id, name);
    }

    public IdName() {

    }

    public IdName(I id, N name) {
        this.id = id;
        this.name = name;
    }
}
