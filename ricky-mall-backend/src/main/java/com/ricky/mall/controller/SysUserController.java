package com.ricky.mall.controller;

import com.ricky.mall.common.Result;
import com.ricky.mall.model.dto.LoginDto;
import com.ricky.mall.model.dto.RegisterDto;
import com.ricky.mall.service.SysUserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class SysUserController {
    @Resource
    private SysUserService sysUserService;
    @GetMapping("/captcha")
    public Result<Map<String,String>> captcha(){
        return sysUserService.Captcha();
    }
    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginDto loginDto){
        return sysUserService.login(loginDto);
    }
    @PostMapping("/register")
    public Result<String> register(@RequestBody RegisterDto registerDto){
        return sysUserService.register(registerDto);
    }
}
