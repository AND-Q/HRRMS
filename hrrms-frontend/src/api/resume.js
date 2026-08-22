import request from '../utils/request'
import axios from 'axios'

/**
 * 简历管理API
 */

// 获取简历列表
export const getResumeList = (params) => {
    return request.get('/resumes', {params})
}

// 获取简历详情
export const getResumeDetail = (id) => {
    return request.get(`/resumes/${id}`)
}

// 更新简历信息
export const updateResume = (id, resumeData) => {
    return request.put(`/resumes/${id}`, resumeData)
}

// 删除简历
export const deleteResume = (id) => {
    return request.delete(`/resumes/${id}`)
}

// 上传简历文件
export const uploadResumeFile = (formData) => {
    return request.post('/resumes/upload', formData, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

// 解析简历文件
export const parseResumeFile = (id) => {
    return request.post(`/resumes/${id}/parse`, {}, {
        timeout: 60000
    })
}

// 下载简历文件
export const downloadResumeFile = (id) => {
    const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081/api'
    const token = localStorage.getItem('authToken')
    return axios.get(`${baseURL}/resumes/${id}/download`, {
        responseType: 'blob',
        headers: {
            Authorization: token ? `Bearer ${token}` : ''
        }
    })
}
