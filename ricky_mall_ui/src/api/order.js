import request from "@/utils/request";

export const createOrder = (data) => {
    return request ({
        url: '/order/create',
        method: 'post',
        data: data
    })
}

export const payOrder = (orderId) => {
  return request({
    // 使用 ES6 模板字符串，把变量拼接到 URL 路径里 (对应后端的 @PathVariable)
    url: `/order/pay/${orderId}`,
    method: 'post' 
  })
}