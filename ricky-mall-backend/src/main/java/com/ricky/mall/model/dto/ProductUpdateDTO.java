package com.ricky.mall.model.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 商品库存/状态修改 DTO
 */
@Data
public class ProductUpdateDTO {

    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long id;

    /**
     * 修改后的库存
     */
    private Integer stock;

    /**
     * 修改后的状态（1-上架 0-下架）
     */
    private Integer status;
}