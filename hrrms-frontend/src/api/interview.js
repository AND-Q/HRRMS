import request from '../utils/request'

/**
 * 面试管理API
 */

// 获取面试列表
export const getInterviewList = (params) => {
    return request.get('/interviews', {params})
}

// 创建面试
export const createInterview = (data) => {
    return request.post('/interviews', data)
}

// 获取面试详情
export const getInterviewDetail = (id) => {
    return request.get(`/interviews/${id}`)
}

// 更新面试信息
export const updateInterview = (id, data) => {
    return request.put(`/interviews/${id}`, data)
}

// 删除面试
export const deleteInterview = (id) => {
    return request.delete(`/interviews/${id}`)
}
