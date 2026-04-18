// 引入刚才造好的“海关检查站”
import request from "@/utils/request";

export const getTop10Products = () => {
    return request({
        url: '/product/top10',
        method: 'get'
    })
}
