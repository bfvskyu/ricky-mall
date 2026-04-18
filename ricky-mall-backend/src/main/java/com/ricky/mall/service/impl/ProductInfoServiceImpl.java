package com.ricky.mall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ricky.mall.common.Result;
import com.ricky.mall.mapper.ProductInfoMapper;
import com.ricky.mall.model.entity.ProductInfo;
import com.ricky.mall.model.vo.ProductVO;
import com.ricky.mall.service.ProductInfoService;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ProductInfoServiceImpl extends ServiceImpl<ProductInfoMapper, ProductInfo> implements ProductInfoService {
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Override
    public Result<List<ProductVO>> getTop10Products() {
        // 1. 🎯 从 Redis 查出 Top 10
        String redisKey = "mall:product:heat";
        Set<ZSetOperations.TypedTuple<String>> top10WithScores = stringRedisTemplate.opsForZSet().reverseRangeWithScores(redisKey, 0, 9);
        if (top10WithScores == null || top10WithScores.isEmpty()) {
            return Result.success(new ArrayList<>());
        }
        // 2. 准备两个容器：一个装 ID 准备去查 MySQL，一个装 分数 准备等会儿绑定
        List<Long> productIds = new ArrayList<>();
        Map<Long,Double> scoreMap = new HashMap<>();
        for (ZSetOperations.TypedTuple<String> tuple : top10WithScores) {
            Long productId = Long.valueOf(tuple.getValue());
            Double score = tuple.getScore(); // 拿到热度分！
            productIds.add(productId);
            scoreMap.put(productId, score);
        }
        // 3. 去 MySQL 查出这批商品的详细信息
        List<ProductInfo> productList = this.listByIds(productIds);
        // 4. 🎯 解决乱序，并缝合数据！
        List<ProductVO> resultList = new ArrayList<>();
        for (Long id : productIds) {
            ProductInfo productInfo = productList.stream().filter(p -> p.getId().equals(id))
                    .findFirst()
                    .orElse(null);
            if (productInfo != null) {
                ProductVO vo = new ProductVO();
                vo.setId(productInfo.getId());
                vo.setName(productInfo.getName());
                vo.setPrice(productInfo.getPrice());
                vo.setHeatScore(scoreMap.get(id));
                resultList.add(vo);
            }
        }
        return Result.success(resultList);

    }
}




















