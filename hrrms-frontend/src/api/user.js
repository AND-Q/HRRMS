import request from '../utils/request'

/**
 * 用户管理API
 */

// 用户登录
export const login = (loginData) => {
    return request.post('/auth/login', loginData)
}

// 用户注册
export const register = (registerData) => {
    return request.post('/auth/register', registerData)
}

// 获取当前用户信息
export const getCurrentUserInfo = () => {
    return request.get('/auth/info')
}

// 用户登出
export const logout = () => {
    return request.post('/auth/logout')
}

// ==================== 用户管理API（仅HR可访问） ====================

// 获取用户列表
export const getUserList = (params) => {
    return request.get('/users', {params})
}

// 获取用户详情
export const getUserDetail = (id) => {
    return request.get(`/users/${id}`)
}

// 创建用户
export const createUser = (userData) => {
    return request.post('/users', userData)
}

// 更新用户信息
export const updateUser = (id, userData) => {
    return request.put(`/users/${id}`, userData)
}

// 删除用户
export const deleteUser = (id) => {
    return request.delete(`/users/${id}`)
}

// 重置用户密码
export const resetUserPassword = (id) => {
    return request.put(`/users/${id}/reset-password`)
}
