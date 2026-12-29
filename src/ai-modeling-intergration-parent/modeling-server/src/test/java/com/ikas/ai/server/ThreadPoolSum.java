package com.ikas.ai.server;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.*;

public class ThreadPoolSum {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        List<Integer> list = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        int threadCount = 4;
        int chunkSize = (list.size() + threadCount - 1) / threadCount;

        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        List<Future<Integer>> futures = new ArrayList<>();

        for (int i = 0; i < list.size(); i += chunkSize) {
            int start = i;
            int end = Math.min(i + chunkSize, list.size());
            List<Integer> subList = list.subList(start, end);
            Future<Integer> future = executorService.submit(new SumTask(subList));
            futures.add(future);
        }

        int sum = 0;
        for (Future<Integer> future : futures) {
            sum += future.get();
        }

        executorService.shutdown();
        System.out.println("总和： " + sum);
    }
}

class SumTask implements Callable<Integer> {
    private List<Integer> list;

    public SumTask(List<Integer> list) {
        this.list = list;
    }

    @Override
    public Integer call() {
        int sum = 0;
        for (int num : list) {
            sum += num;
        }
        return sum;
    }
}
