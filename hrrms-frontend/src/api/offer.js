import request from '../utils/request'

/**
 * 录用管理API
 */

// 分页查询录用记录
export const getOfferList = (params) => {
    return request.get('/offers', { params })
}

// 创建录用记录
export const createOffer = (data) => {
    return request.post('/offers', data)
}

// 获取录用详情
export const getOfferDetail = (id) => {
    return request.get(`/offers/${id}`)
}

// 更新录用记录
export const updateOffer = (data) => {
    return request.put('/offers', data)
}

// 删除录用记录
export const deleteOffer = (id) => {
    return request.delete(`/offers/${id}`)
}

// 更新录用状态
export const updateOfferStatus = (id, status) => {
    return request.put(`/offers/${id}/status`, null, {
        params: { status }
    })
}

// 更新合同签署状态
export const updateContractStatus = (id, status) => {
    return request.put(`/offers/${id}/contract`, null, {
        params: { status }
    })
}

// 更新入职材料提交状态
export const updateDocumentsStatus = (id, status) => {
    return request.put(`/offers/${id}/documents`, null, {
        params: { status }
    })
}

// 获取所有录用记录（供统计服务调用）
export const getAllOffers = () => {
    return request.get('/offers/all')
}

// 获取通过面试的记录（用于创建录用时选择）
export const getPassedInterviews = () => {
    return request.get('/interviews', {
        params: {
            pageNum: 1,
            pageSize: 100,
            interviewStatus: 1,
            interviewResult: 1
        }
    })
}
