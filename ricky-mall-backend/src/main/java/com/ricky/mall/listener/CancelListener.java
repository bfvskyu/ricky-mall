package com.ricky.mall.listener;

import com.mysql.cj.protocol.Message;
import com.ricky.mall.service.OrderMasterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CancelListener {
    @Autowired
    private OrderMasterService orderMasterService;
    @RabbitListener(queues = "mall.order.dlx.queue")
    public void handleCancel(Long orderId) {
        log.info("💀 收到死信！订单 [{}] 已超过支付时间，准备执行处决逻辑...",orderId);
        try {
            // 毫不犹豫地呼叫你刚才写的那个包含所有校验和退库逻辑的 cancelOrder 方法！
            orderMasterService.cancelOrder(orderId);
            log.info("✅ 订单 [{}] 处决完毕，库存已回滚！", orderId);
        }catch (Exception e){
            log.error("❌ 订单 [{}] 取消失败！原因: {}", orderId, e.getMessage());
        }
    }
}
