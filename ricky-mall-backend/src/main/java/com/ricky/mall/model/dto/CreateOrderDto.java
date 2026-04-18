package com.ricky.mall.model.dto;

import lombok.Data;

@Data
public class CreateOrderDto {
    private Long productId;
    private Integer buyQuantity;
}
