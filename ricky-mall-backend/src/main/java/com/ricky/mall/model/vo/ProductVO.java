package com.ricky.mall.model.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductVO {
    private Long id;
    private String name;
    private BigDecimal price;
    private Double heatScore;
}
