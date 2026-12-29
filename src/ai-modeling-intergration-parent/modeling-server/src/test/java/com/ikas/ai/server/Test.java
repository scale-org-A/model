package com.ikas.ai.server;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Test {

    public static void main(String[] args) throws Exception{

        int parseInt = Integer.parseInt("0x7F", 16);
        System.out.println(parseInt);

        ExecutorService executor = Executors.newFixedThreadPool(10);

        CompletableFuture<Object> task1 = CompletableFuture.supplyAsync(() -> {
            System.out.println("单号check线程" + Thread.currentThread().getId());
            //单号check接口 校验失败抛出异常

            return "账单实体信息";
        }, executor);
        CompletableFuture<Object> task2 = CompletableFuture.supplyAsync(() -> {
            System.out.println("收款单生成线程" + Thread.currentThread().getId());
            try {
                //收款单生成
                Thread.sleep(3000);
                System.out.println("任务2结束：");
                return "账单编号";
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            return 1;
        }, executor);

        //task1、task2 执行完执行task3 ,需要感知task1和task2的执行结果
        CompletableFuture<Boolean> future = task1.thenCombineAsync(task2, (t1, t2) -> {

            System.out.println("账单金额回写线程" + Thread.currentThread().getId());
            // t1 、t2返回判断

            //回写返回结果
            return Boolean.TRUE;
        }, executor);

        System.out.println(future.get());

        executor.shutdown();
    }
}
