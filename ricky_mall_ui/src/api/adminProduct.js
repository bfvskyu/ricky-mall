import request from '@/utils/request'

/**
 * 分页查询商品列表
 * @param {Object} params - { page, size, keyword }
 * @returns {Promise}
 */
export function getProductList(params) {
  return request({
    url: '/products/list',
    method: 'get',
    params
  })
}

/**
 * 修改商品库存和状态
 * @param {Object} data - { id, stock, status }
 * @returns {Promise}
 */
export function updateProduct(data) {
  return request({
    url: '/products/update',
    method: 'put',
    data
  })
}
