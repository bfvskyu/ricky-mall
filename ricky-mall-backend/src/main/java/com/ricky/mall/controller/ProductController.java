package com.ricky.mall.controller;

import com.ricky.mall.common.Result;
import com.ricky.mall.model.vo.ProductVO;
import com.ricky.mall.service.ProductInfoService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/product")
public class ProductController {
    @Resource
    private ProductInfoService productInfoService;
    @GetMapping("/top10")
    public Result<List<ProductVO>> top10() {
        return productInfoService.getTop10Products();
    }
}
