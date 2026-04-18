package com.ricky.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ricky.mall.common.Result;
import com.ricky.mall.model.dto.LoginDto;
import com.ricky.mall.model.dto.RegisterDto;
import com.ricky.mall.model.entity.SysUser;

import java.util.Map;

public interface SysUserService extends IService<SysUser> {
    Result<Map<String,String>> Captcha();
    Result<String> login(LoginDto loginDto);
    Result<String> register(RegisterDto registerDto);
}
