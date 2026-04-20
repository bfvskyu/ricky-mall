package com.ricky.mall.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ricky.mall.common.Result;
import com.ricky.mall.mapper.OrderDetailMapper;
import com.ricky.mall.mapper.OrderMasterMapper;
import com.ricky.mall.mapper.ProductInfoMapper;
import com.ricky.mall.mapper.SysUserMapper;
import com.ricky.mall.model.dto.CreateOrderDto;
import com.ricky.mall.model.entity.OrderDetail;
import com.ricky.mall.model.entity.OrderMaster;
import com.ricky.mall.model.entity.ProductInfo;
import com.ricky.mall.model.entity.SysUser;
import com.ricky.mall.service.OrderMasterService;
import com.ricky.mall.service.ProductInfoService;
import com.ricky.mall.service.SmsService;
import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@Slf4j
public class OrderMasterServiceImpl extends ServiceImpl<OrderMasterMapper,OrderMaster> implements OrderMasterService {
@Resource
private SysUserMapper sysUserMapper;
@Resource
private ProductInfoMapper productInfoMapper;
@Resource
private OrderDetailMapper orderDetailMapper;
@Resource
private StringRedisTemplate stringRedisTemplate;
@Resource
private ProductInfoService productInfoService;
@Resource
private RabbitTemplate rabbitTemplate;
@Resource
private SmsService smsService; // 💡 注入短信服务

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> createOrder(CreateOrderDto createOrderDto) {
        // 1. 获取当前登录用户 ID (用 Sa-Token)
        long id = StpUtil.getLoginIdAsLong();
        SysUser sysUser = sysUserMapper.selectById(id);
        if(sysUser==null){
            return Result.error("获取用户消息失败");
        }
        // 2. 查商品信息 (ProductInfo)
        LambdaQueryWrapper<ProductInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProductInfo::getId,createOrderDto.getProductId());
        ProductInfo productInfo = productInfoMapper.selectOne(queryWrapper);
        if(productInfo==null){
            return Result.error("商品不存在");
        }
        if(productInfo.getStock()<createOrderDto.getBuyQuantity() || productInfo.getStatus() == 0){
            return Result.error("商品库存不足");
        }



        //3. 🎯核心：乐观锁扣减库存！
        UpdateWrapper<ProductInfo> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",createOrderDto.getProductId())
                .ge("stock",createOrderDto.getBuyQuantity())
                .eq("version",productInfo.getVersion())
                .setSql("stock=stock-"+createOrderDto.getBuyQuantity()+",version=version+1,status = CASE WHEN stock - " + createOrderDto.getBuyQuantity() + " <= 0 THEN 0 ELSE status END");
        int rows =  productInfoMapper.update(null,updateWrapper);
        if(rows == 0){
            // 抛出异常的形式！
            // 真实开发中我们会抛出自定义的 BusinessException，现在你可以直接抛 RuntimeException。
            // 一旦抛出，代码立刻终止，Spring 的 @Transactional 会瞬间拦截并回滚整个事务！
            throw new RuntimeException("手慢了，商品太火爆已被抢空，或服务器拥挤！");
        }
        // 4. 计算总价：totalAmount = 商品最新单价 * buyQuantity
        BigDecimal price = productInfo.getPrice();
        BigDecimal totalAmount = price.multiply(BigDecimal.valueOf(createOrderDto.getBuyQuantity()));
        // 5. 生成订单主表 (OrderMaster)
        String noId = IdUtil.getSnowflakeNextIdStr();
        OrderMaster orderMaster = new OrderMaster();
        orderMaster.setOrderNo(noId);
        orderMaster.setUserId(id);
        orderMaster.setTotalAmount(totalAmount);
        orderMaster.setStatus(0);
        orderMaster.setPayTime(LocalDateTime.now());
        this.save(orderMaster);
        // 6. 生成订单明细表 (OrderDetail)
        OrderDetail orderDetail = new OrderDetail();
        orderDetail.setProductId(createOrderDto.getProductId());
        orderDetail.setProductName(productInfo.getName());
        orderDetail.setProductPrice(price);
        orderDetail.setQuantity(createOrderDto.getBuyQuantity());
        orderDetail.setOrderId(orderMaster.getId());
        orderDetailMapper.insert(orderDetail);
        String redisKey = "mall:product:heat";
        stringRedisTemplate.opsForZSet().incrementScore(redisKey,String.valueOf(createOrderDto.getProductId()),10);
        rabbitTemplate.convertAndSend("","mall.order.wait.queue2",String.valueOf(orderMaster.getId()));
        return Result.success("下单成功，订单号为: "+noId);
    }

    @Override
    public Result<String> cancelOrder(Long orderId) {
        OrderMaster orderMaster = baseMapper.selectById(orderId);
        if(orderMaster==null){
            return Result.error("订单不存在!!");
        }
        if(orderMaster.getStatus()!=0){
            return Result.success("订单已被处理（支付或手动取消）");
        }
        // 2. 查订单明细
        LambdaQueryWrapper<OrderDetail> odWrapper = new LambdaQueryWrapper<>();
        odWrapper.eq(OrderDetail::getOrderId, orderMaster.getId());
        OrderDetail orderDetail = orderDetailMapper.selectOne(odWrapper);

        if (orderDetail == null) {
            return Result.error("数据异常：找不到订单明细！");
        }
        UpdateWrapper<ProductInfo> productWrapper = new UpdateWrapper<>();
        productWrapper.eq("id",orderDetail.getProductId())
                .setSql("stock=stock+" + orderDetail.getQuantity() +",version=version+1,status = 1");
        productInfoService.update(productWrapper);
        orderMaster.setStatus(4);
        this.updateById(orderMaster);
        return Result.success("已取消订单");
    }

    @Override
    public Result payOrder(Long orderId) {
        UpdateWrapper<OrderMaster> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", orderId);
        wrapper.set("status", 1);
        this.update(wrapper);
        return Result.success("模拟支付成功，状态已更新为已支付！");
    }
    // 💡 这是一个专门用来测试异步的小实验方法
    public String mockCreateOrder() {
        log.info("🚀 [主业务] 用户点击了下单！当前主线程: {}", Thread.currentThread().getName());

        // 1. 扣减库存 (极速)
        // 2. 插入订单表 (极速)
        String mockOrderId = "ORDER_2026_8888";

        // 3. 【高潮来了】呼叫小弟去发短信，主线程绝不等待！
        log.info("🚀 [主业务] 核心逻辑处理完毕，呼叫小弟去发短信...");
        smsService.sendOrderSuccessSms("13812345678", mockOrderId);

        log.info("🚀 [主业务] 已经把任务交给了小弟，主线程立刻返回成功给用户！");
        return mockOrderId;
    }
}
