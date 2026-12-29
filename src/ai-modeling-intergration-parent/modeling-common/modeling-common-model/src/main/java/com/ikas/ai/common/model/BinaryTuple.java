package com.ikas.ai.common.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @Description: 二元的元组
 * @Author: qi.yilai
 * @Date: 2022/9/15 18:35
 * @Version: 1.0.0
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class BinaryTuple<T1, T2> {

    private T1 data1;

    private T2 data2;

    public static <T1, T2> BinaryTuple<T1, T2> empty() {
        return new BinaryTuple<>();
    }

    public static <T1, T2> BinaryTuple<T1, T2> of(T1 data1, T2 data2) {
        return new BinaryTuple<>(data1, data2);
    }

    @Override
    public String toString() {
        return "{\"data1\": " + data1.toString() + ", \"data2\": " + data2.toString() + "}";
    }
}
