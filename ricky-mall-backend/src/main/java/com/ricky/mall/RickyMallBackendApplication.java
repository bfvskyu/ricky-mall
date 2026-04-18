package com.ricky.mall;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.ricky.mall.mapper")
public class RickyMallBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(RickyMallBackendApplication.class, args);
    }

}
