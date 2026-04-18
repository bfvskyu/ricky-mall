package com.ricky.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ricky.mall.common.Result;
import com.ricky.mall.model.dto.ProductQueryDTO;
import com.ricky.mall.model.dto.ProductUpdateDTO;
import com.ricky.mall.model.entity.ProductInfo;
import com.ricky.mall.model.vo.ProductAdminVO;
import com.ricky.mall.service.ProductInfoService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
public class AdminProductController {
    @Resource
    private ProductInfoService productInfoService;
    @GetMapping("/list")
    public Result<Page<ProductAdminVO>> list(@Validated ProductQueryDTO queryDTO){
        // 1. 构建分页对象
        Page<ProductInfo> page = new Page<>(queryDTO.getPage(), queryDTO.getSize());
        // 2. 构建查询条件
        LambdaQueryWrapper<ProductInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(queryDTO.getKeyword() != null && !queryDTO.getKeyword().trim().isEmpty(),
                ProductInfo::getName, queryDTO.getKeyword());
        // 3. 执行分页查询
        Page<ProductInfo> pageResult = productInfoService.page(page, queryWrapper);
        // 4. Entity → VO 转换
        Page<ProductAdminVO> voPage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        List<ProductAdminVO> voList = pageResult.getRecords().stream()
                .map(e ->{
                    ProductAdminVO vo = new ProductAdminVO();
                    BeanUtils.copyProperties(e, vo);
                    return vo;
                }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return Result.success(voPage);
    }
    @PutMapping("/update")
    @Transactional(rollbackFor = Exception.class)
    public Result<String> update(@RequestBody @Validated ProductUpdateDTO updateDTO){
        ProductInfo productInfo = new ProductInfo();
        productInfo.setId(updateDTO.getId());
        if (updateDTO.getStatus() != null){
            productInfo.setStatus(updateDTO.getStatus());
        }
        if (updateDTO.getStock() != null){
            productInfo.setStock(updateDTO.getStock());
        }
        boolean updated = productInfoService.updateById(productInfo);
        return updated  ? Result.success("修改成功") : Result.error("修改失败");
    }
}

