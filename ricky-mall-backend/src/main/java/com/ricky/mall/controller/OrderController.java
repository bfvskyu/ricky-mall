package com.ricky.mall.controller;

import com.ricky.mall.common.Result;
import com.ricky.mall.model.dto.CreateOrderDto;
import com.ricky.mall.service.OrderMasterService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    @Resource
    private OrderMasterService orderMasterService;
    @PostMapping("/create")
    public Result<String> createOrder(@RequestBody CreateOrderDto createOrderDto) {
        return orderMasterService.createOrder(createOrderDto);
    }
    @GetMapping("/cancel/{orderId}")
    public Result<String> cancelOrder(@PathVariable Long orderId){
        return orderMasterService.cancelOrder(orderId);
    }
    @PostMapping("/pay/{orderId}")
    public Result payOrder(@PathVariable Long orderId){
        return orderMasterService.payOrder(orderId);
    }

}
