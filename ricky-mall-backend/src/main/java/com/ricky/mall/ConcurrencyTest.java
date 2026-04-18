package com.ricky.mall;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConcurrencyTest {
    public static void main(String[] args) {
        // 1. 招募 100 个敢死队（线程）
        int threads = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threads);

        // 2. 准备一把发令枪（初始值为 1，代表 1 枪）
        CountDownLatch startGun = new CountDownLatch(1);

        // 自带的 HTTP 客户端
        HttpClient client = HttpClient.newHttpClient();

        // 🚨 注意：把你刚才在 Postman 里能成功下单的 Token 粘贴到这里！
        String token = "0872520b-fdf6-4bb2-a09d-8494f4c27777";

        // 目标：买 1 号商品（库存只有 5 个的机械键盘），买 1 件
        String jsonBody = "{\"productId\": 1, \"buyQuantity\": 1}";

        System.out.println("敢死队正在就位...");

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    // 3. 所有线程走到这里，都会被拦住，等待发令枪响
                    startGun.await();

                    // 4. 枪响后，瞬间发出 HTTP 请求
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create("http://localhost:8080/api/order/create")) // 确保你的接口路径是这个
                            .header("Content-Type", "application/json")
                            .header("Authorization", token)
                            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                            .build();

                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                    System.out.println("服务器返回: " + response.body());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }

        try {
            // 给线程 2 秒钟的时间全部就位
            Thread.sleep(2000);
            System.out.println("====== 发令枪响！100个并发请求同时冲刺！ ======");

            // 5. 扣动扳机！（计数器变为 0，刚才被拦住的 100 个线程瞬间全部释放）
            startGun.countDown();

        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            executor.shutdown();
        }
    }

}
