package com.ricky.mall;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@MapperScan("com.ricky.mall.mapper")
@EnableAsync
public class RickyMallBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(RickyMallBackendApplication.class, args);
    }

}
