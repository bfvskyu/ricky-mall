import request from '@/utils/request'

// 获取图形验证码
export const getCaptcha = () => {
  return request({
    url: '/auth/captcha',
    method: 'get'
  })
}

// 登录接口
export const login = (data) => {
  return request({
    url: '/auth/login',
    method: 'post',
    data: data
  })
}

//注册接口
export const register = (data) => {
  return request({
    url: '/auth/login',
    method: 'post',
    data: data
  })
}