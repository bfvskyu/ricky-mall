package com.ricky.mall.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SmsService {

    /**
     * 模拟发送短信的方法
     * 加了 @Async，Spring 会自动把它扔给后台线程池执行！
     */
    @Async
    public void sendOrderSuccessSms(String phone, String orderId) {
        // 打印当前干活的线程名字
        log.info("👉 [短信服务] 开始干活！当前执行线程: {}", Thread.currentThread().getName());

        long start = System.currentTimeMillis();
        try {
            // 模拟调用第三方短信接口的极其卡顿的网络延迟 (卡 2.5 秒)
            Thread.sleep(2500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        long end = System.currentTimeMillis();

        log.info("✅ [短信服务] 短信发送成功！手机号: {}, 订单号: {}, 耗时: {} ms", phone, orderId, (end - start));
    }
}
