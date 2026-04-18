package com.ricky.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ricky.mall.common.Result;
import com.ricky.mall.model.entity.ProductInfo;
import com.ricky.mall.model.vo.ProductVO;

import java.util.List;

public interface ProductInfoService extends IService<ProductInfo> {
    Result<List<ProductVO>> getTop10Products();
}
