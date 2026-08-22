import request from '../utils/request'

/**
 * 岗位管理API
 */

// 获取岗位列表
export const getJobList = (params) => {
    return request.get('/jobs', {params})
}

// 获取岗位详情
export const getJobDetail = (id) => {
    return request.get(`/jobs/${id}`)
}

// 创建岗位
export const createJob = (data) => {
    return request.post('/jobs', data)
}

// 更新岗位信息
export const updateJob = (id, data) => {
    return request.put(`/jobs/${id}`, data)
}

// 更新岗位状态
export const updateJobStatus = (id, status) => {
    return request.put(`/jobs/${id}/status`, {status})
}

// 删除岗位
export const deleteJob = (id) => {
    return request.delete(`/jobs/${id}`)
}

// 申请岗位
export const applyJob = (id) => {
    return request.post(`/jobs/${id}/apply`)
}
