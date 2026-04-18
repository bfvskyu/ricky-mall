package com.ricky.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@TableName("order_master")
public class OrderMaster {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private Long userId;

    private BigDecimal totalAmount;
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    // 支付时间不需要自动填充，只有当用户真付钱了，业务代码才去 update 它
    private LocalDateTime payTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
