import java.util.concurrent.CompletableFuture;

public class MultiThreadExample {
    public static void main(String[] args) throws Exception {
        CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> {
            // 第一个业务处理
            String result = "0";
            return result;
        });

        CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> {
            // 第二个业务处理
            String result = "1";
            return result;
        });

        CompletableFuture<String> future3 = CompletableFuture.supplyAsync(() -> {
            // 第三个业务处理
            String result = "0";
            return result;
        });

        CompletableFuture<Void> allFutures = CompletableFuture.allOf(future1, future2, future3);

        CompletableFuture<String> combinedFuture = allFutures.thenCombine(future1, (voidResult, result1) -> {
            // 对结果1进行处理
            // ...
            return result1;
        }).thenCombine(future2, (combinedResult1, result2) -> {
            // 对结果2进行处理
            // ...
            return result2;
        }).thenCombine(future3, (combinedResult2, result3) -> {
            // 对结果3进行处理
            // ...
            return result3;
        });

        String finalResult = combinedFuture.get();
        System.out.println(finalResult);
    }
}
