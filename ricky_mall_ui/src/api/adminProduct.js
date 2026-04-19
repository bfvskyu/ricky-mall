import request from '@/utils/request'

export function getProductList(params) {
  return request({
    url: '/products/list', // 💡 这是你改过的带 s 的路径
    method: 'get',
    params
  })
}

export function updateProduct(data) {
  return request({
    url: '/products/update',
    method: 'put',
    data
  })
}