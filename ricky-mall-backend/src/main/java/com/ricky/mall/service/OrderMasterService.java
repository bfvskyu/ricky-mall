package com.ricky.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ricky.mall.common.Result;
import com.ricky.mall.model.dto.CreateOrderDto;
import com.ricky.mall.model.entity.OrderMaster;

public interface OrderMasterService extends IService<OrderMaster> {
    Result<String> createOrder(CreateOrderDto createOrderDto);
    Result<String> cancelOrder(Long orderId);
    Result payOrder(Long orderId);
}
