import request from '../utils/request'

/**
 * 申请管理API
 */

// 获取申请列表（应聘者查看自己的申请状态）
export const getApplicationList = () => {
    return request.get('/applications')
}

// 接受录用通知
export const acceptOffer = (id) => {
    return request.put(`/offers/${id}/status`, null, {
        params: { status: 1 }
    })
}

// 拒绝录用通知
export const rejectOffer = (id) => {
    return request.put(`/offers/${id}/status`, null, {
        params: { status: 2 }
    })
}
