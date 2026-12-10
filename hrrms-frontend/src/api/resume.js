import request from '../utils/request'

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

// 提交异步解析任务
export const parseResumeFile = (id, force = false) => {
    return request.post(`/resumes/${id}/parse`, {}, {
        params: { force },
        timeout: 10000
    })
}

// 查询最新解析任务状态
export const getResumeParseStatus = (id) => {
    return request.get(`/resumes/${id}/parse-status`)
}

// 下载简历文件（由 request 统一携带 JWT）
export const downloadResumeFile = (id) => {
    return request.get(`/resumes/${id}/download`, {
        responseType: 'blob'
    })
}