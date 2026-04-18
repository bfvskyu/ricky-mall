package com.ricky.mall.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ricky.mall.common.Result;
import com.ricky.mall.mapper.SysUserMapper;
import com.ricky.mall.model.dto.LoginDto;
import com.ricky.mall.model.dto.RegisterDto;
import com.ricky.mall.model.entity.SysUser;
import com.ricky.mall.service.SysUserService;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Override
    public Result<Map<String, String>> Captcha() {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 2);
        String imageBase64Data = captcha.getImageBase64Data();
        String code = captcha.getCode();
        System.out.println("【管理员作弊提示专用】验证码是："+code);
        String uuid = IdUtil.simpleUUID();
        String key = "captcha:uuid:" + uuid;
        stringRedisTemplate.opsForValue().set(key,code,80, TimeUnit.SECONDS);
        HashMap<String,String> map = new HashMap<>();
        map.put("image",imageBase64Data);
        map.put("uuid",uuid);
        return Result.success(map);
    }

    @Override
    public Result<String> login(@RequestBody LoginDto loginDto) {
        String key = "captcha:uuid:"+loginDto.getUuid();
        String redisCode = stringRedisTemplate.opsForValue().get(key);
        if(redisCode==null){
            return Result.error("验证码不能为空");
        }
        if (!redisCode.equalsIgnoreCase(loginDto.getCode())) {
            return Result.error("验证码错误或超时");
        }
        stringRedisTemplate.delete(key);
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<SysUser>();
        queryWrapper.eq(SysUser::getUsername,loginDto.getUsername());
        SysUser sysUser = baseMapper.selectOne(queryWrapper);
        if(sysUser==null){
            return Result.error("用户不存在，请注册!");
        }
        if(!sysUser.getPassword().equals(loginDto.getPassword())){
            return Result.error("密码错误");
        }
        if (sysUser.getStatus() == 1){
            return Result.error("账号封禁中");
        }
        StpUtil.login(sysUser.getId());
        String token =StpUtil.getTokenValue();
        return Result.success(token);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> register(RegisterDto registerDto) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername,registerDto.getUsername());
        SysUser sysUser = baseMapper.selectOne(queryWrapper);
        if(sysUser!=null){
            return Result.error("用户名已存在");
        }
        if(!registerDto.getPassword().equals(registerDto.getConfirmPassword())){
            return Result.error("两次密码不一致");
        }
        SysUser newUser = new SysUser();
        newUser.setUsername(registerDto.getUsername());
        newUser.setPassword(registerDto.getPassword());
        newUser.setStatus(0);
        newUser.setNickname(registerDto.getNickname());
        newUser.setPhone(registerDto.getPhone());
        save(newUser);
        return Result.success("注册成功!");
    }
}
