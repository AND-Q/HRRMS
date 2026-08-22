package com.hrrms.resume.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hrrms.common.dto.PageResponse;

import com.hrrms.resume.dto.ResumePageRequest;
import com.hrrms.resume.dto.ResumeParseResult;
import com.hrrms.resume.dto.ResumeUpdateRequest;
import com.hrrms.resume.dto.ResumeVO;
import com.hrrms.resume.entity.Resume;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 简历服务接口
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
public interface ResumeService extends IService<Resume> {

    /**
     * 更新简历信息（仅HR可操作）
     *
     * @param id 简历ID
     * @param updateRequest 更新请求
     * @return 简历信息
     */
    ResumeVO updateResume(Long id, ResumeUpdateRequest updateRequest);

    /**
     * 根据ID获取简历信息（仅HR可操作）
     *
     * @param id 简历ID
     * @return 简历信息
     */
    ResumeVO getResumeById(Long id);

    /**
     * 分页查询简历列表（仅HR可操作）
     *
     * @param pageRequest 分页请求
     * @return 简历列表
     */
    PageResponse<ResumeVO> getResumeList(ResumePageRequest pageRequest);

    /**
     * 删除简历（仅HR可操作）
     *
     * @param id 简历ID
     */
    void deleteResume(Long id);

    /**
     * 上传简历文件（仅HR可操作）
     *
     * @param file 简历文件
     * @return 简历信息
     */
    ResumeVO uploadResumeFile(MultipartFile file);

    /**
     * 上传简历文件并关联应聘者
     *
     * @param file 简历文件
     * @param candidateId 应聘者ID
     * @param jobId 申请的岗位ID（可选）
     * @return 简历信息
     */
    ResumeVO uploadResumeFile(MultipartFile file, Long candidateId, Long jobId);

    /**
     * 检查应聘者是否已有简历
     *
     * @param candidateId 应聘者ID
     * @return 是否已有简历
     */
    boolean hasResumeByCandidate(Long candidateId);

    /**
     * 解析简历文件（仅HR可操作）
     *
     * @param id 简历ID
     * @return 解析结果
     */
    ResumeParseResult parseResumeFile(Long id);

    /**
     * 下载简历文件
     *
     * @param id 简历ID
     * @return 文件字节数组
     */
    byte[] downloadResumeFile(Long id);

    /**
     * 获取所有简历（供统计服务调用）
     *
     * @return 所有简历列表
     */
    List<ResumeVO> getAllResumes();



    /**
     * 转换为VO对象
     *
     * @param resume 简历实体
     * @return 简历VO
     */
    ResumeVO convertToVO(Resume resume);
}
