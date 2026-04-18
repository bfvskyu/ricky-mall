package com.ricky.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@TableName("product_info")
public class ProductInfo {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String category;

    // 电商系统的价格绝对、绝对、绝对不能用 Double 或 Float！
    // 必须用 BigDecimal，否则 0.1 + 0.2 = 0.300000004 会让你赔得倾家荡产。
    private BigDecimal price;

    private Integer stock;
    private Integer sales;
    private Integer status;

    // 心机3：乐观锁注解！这是咱们未来防止“10万人抢1个商品”被超卖的核心武器。
    @Version
    private Integer version;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

}
