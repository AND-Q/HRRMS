package com.hrrms.resume.controller;

import com.hrrms.common.dto.PageResponse;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.Result;
import com.hrrms.common.result.ResultCode;
import com.hrrms.common.utils.CommonUtil;

import com.hrrms.resume.dto.ResumePageRequest;
import com.hrrms.resume.dto.ParseTaskStatusVO;
import com.hrrms.resume.dto.ParseTaskSubmitResponse;
import com.hrrms.resume.dto.ResumeUpdateRequest;
import com.hrrms.resume.dto.ResumeVO;
import com.hrrms.resume.parse.ResumeParseTaskService;
import com.hrrms.resume.service.ResumeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 简历管理控制器（仅HR可访问）
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@RestController
@RequestMapping("/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;
    private final ResumeParseTaskService parseTaskService;

    /**
     * 分页查询简历列表
     *
     * @param pageRequest 分页请求
     * @param userType 当前用户类型
     * @return 简历列表
     */
    @GetMapping
    public Result<PageResponse<ResumeVO>> getResumeList(
            @Validated ResumePageRequest pageRequest,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        CommonUtil.checkHRPermission(userType);

        log.info("分页查询简历列表: {}", pageRequest);
        PageResponse<ResumeVO> pageResponse = resumeService.getResumeList(pageRequest);
        return Result.success(pageResponse);
    }

    /**
     * 根据ID获取简历信息
     *
     * @param id 简历ID
     * @param userType 当前用户类型
     * @return 简历信息
     */
    @GetMapping("/{id}")
    public Result<ResumeVO> getResumeById(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        CommonUtil.checkHRPermission(userType);

        log.info("获取简历信息: {}", id);
        ResumeVO resumeVO = resumeService.getResumeById(id);
        return Result.success(resumeVO);
    }

    /**
     * 更新简历信息
     *
     * @param id 简历ID
     * @param updateRequest 更新请求
     * @param userType 当前用户类型
     * @return 简历信息
     */
    @PutMapping("/{id}")
    public Result<ResumeVO> updateResume(
            @PathVariable("id") Long id,
            @Validated @RequestBody ResumeUpdateRequest updateRequest,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        CommonUtil.checkHRPermission(userType);

        log.info("更新简历信息: {}", id);
        ResumeVO resumeVO = resumeService.updateResume(id, updateRequest);
        return Result.success("更新成功", resumeVO);
    }

    /**
     * 删除简历
     *
     * @param id 简历ID
     * @param userType 当前用户类型
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteResume(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        CommonUtil.checkHRPermission(userType);

        log.info("删除简历: {}", id);
        resumeService.deleteResume(id);
        return Result.success();
    }

    /**
     * 上传简历文件（HR和应聘者共用）
     *
     * @param file 简历文件
     * @param candidateId 应聘者ID
     * @param jobId 申请的岗位ID（可选）
     * @return 简历信息
     */
    @PostMapping("/upload")
    public Result<ResumeVO> uploadResumeFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("candidateId") Long candidateId,
            @RequestParam(value = "jobId", required = false) Long jobId,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        log.info("上传简历文件: {}, 关联应聘者ID: {}, 申请岗位ID: {}", file.getOriginalFilename(), candidateId, jobId);

        // 验证应聘者ID
        if (candidateId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "应聘者ID不能为空");
        }

        if (CommonUtil.isHR(userType)) {
            // HR can upload resumes for candidates.
        } else if (CommonUtil.isCandidate(userType)) {
            if (userId == null || !candidateId.equals(userId)) {
                throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只能上传自己的简历");
            }
        } else {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        ResumeVO resumeVO = resumeService.uploadResumeFile(file, candidateId, jobId);
        return Result.success("上传成功", resumeVO);
    }

    /**
     * 提交异步解析任务（仅 HR）。
     *
     * <p>返回 HTTP 202，响应体仍是 Result.success，兼容前端 code === 200 约定。</p>
     */
    @PostMapping("/{id}/parse")
    public ResponseEntity<Result<ParseTaskSubmitResponse>> parseResumeFile(
            @PathVariable("id") Long id,
            @RequestParam(value = "force", defaultValue = "false") boolean force,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        CommonUtil.checkHRPermission(userType);
        ParseTaskSubmitResponse response = parseTaskService.submitParse(id, force);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Result.success("解析任务已提交", response));
    }

    /**
     * 查询某份简历最新解析任务状态（仅 HR）。
     */
    @GetMapping("/{id}/parse-status")
    public Result<ParseTaskStatusVO> getParseStatus(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        CommonUtil.checkHRPermission(userType);
        return Result.success(parseTaskService.getLatestStatus(id));
    }

    /**
     * 按任务 ID 查询解析任务状态（仅 HR）。
     */
    @GetMapping("/parse-tasks/{taskId}")
    public Result<ParseTaskStatusVO> getParseTask(
            @PathVariable("taskId") Long taskId,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        CommonUtil.checkHRPermission(userType);
        return Result.success(parseTaskService.getTaskStatus(taskId));
    }

    /**
     * 下载简历文件
     *
     * @param id 简历ID
     * @param userType 当前用户类型
     * @return 文件内容
     * 验证权限 → 查数据库 → 读文件 → 设置下载头 → 返回给浏览器，下载文件
     */
    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadResumeFile(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        
        CommonUtil.checkHRPermission(userType);

        log.info("下载简历文件: {}", id);

        try {
            // 获取简历信息和文件内容
            ResumeVO resumeVO = resumeService.getResumeById(id);
            log.info("获取简历信息成功: {}, 文件名: {}", id, resumeVO.getOriginalFilename());

            byte[] fileContent = resumeService.downloadResumeFile(id);
            log.info("读取文件内容成功: {}, 文件大小: {} bytes", id, fileContent.length);

            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", resumeVO.getOriginalFilename());

            log.info("开始返回文件响应: {}", id);
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileContent);
        } catch (Exception e) {
            log.error("下载简历文件失败: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }



    /**
     * 获取所有简历（供统计服务调用）
     *
     * @param userType 当前用户类型
     * @return 简历列表
     */
    @GetMapping("/all")
    public Result<List<ResumeVO>> getAllResumes(@RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        CommonUtil.checkHRPermission(userType);

        log.info("获取所有简历数据（统计服务调用）");
        List<ResumeVO> allResumes = resumeService.getAllResumes();
        return Result.success(allResumes);
    }
}
