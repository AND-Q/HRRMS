package com.hrrms.resume.controller;

import com.hrrms.common.exception.GlobalExceptionHandler;
import com.hrrms.resume.dto.ParseTaskStatusVO;
import com.hrrms.resume.dto.ParseTaskSubmitResponse;
import com.hrrms.resume.parse.ParseTaskStatus;
import com.hrrms.resume.parse.ResumeParseTaskService;
import com.hrrms.resume.service.ResumeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ResumeController.class)
@Import(GlobalExceptionHandler.class)
class ResumeControllerParseTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ResumeService resumeService;

    @MockitoBean
    private ResumeParseTaskService parseTaskService;

    @Test
    void hrSubmitReturns202WithResultCode200() throws Exception {
        ParseTaskSubmitResponse response = new ParseTaskSubmitResponse();
        response.setTaskId(101L);
        response.setResumeId(1L);
        response.setStatus(ParseTaskStatus.PENDING);
        response.setTraceId("trace-1");
        when(parseTaskService.submitParse(1L, false)).thenReturn(response);

        mockMvc.perform(post("/resumes/1/parse")
                        .header("X-User-Type", "0"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.taskId").value(101))
                .andExpect(jsonPath("$.data.status").value("PENDING"));
    }

    @Test
    void candidateCannotSubmitParseTask() throws Exception {
        mockMvc.perform(post("/resumes/1/parse")
                        .header("X-User-Type", "1"))
                .andExpect(status().isForbidden());

        verify(parseTaskService, never()).submitParse(1L, false);
    }

    @Test
    void hrCanReadParseStatus() throws Exception {
        ParseTaskStatusVO vo = new ParseTaskStatusVO();
        vo.setTaskId(101L);
        vo.setResumeId(1L);
        vo.setStatus(ParseTaskStatus.SUCCEEDED);
        when(parseTaskService.getLatestStatus(1L)).thenReturn(vo);

        mockMvc.perform(get("/resumes/1/parse-status")
                        .header("X-User-Type", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("SUCCEEDED"));
    }

    @Test
    void hrCanReadTaskById() throws Exception {
        ParseTaskStatusVO vo = new ParseTaskStatusVO();
        vo.setTaskId(101L);
        vo.setResumeId(1L);
        vo.setStatus(ParseTaskStatus.PENDING);
        when(parseTaskService.getTaskStatus(101L)).thenReturn(vo);

        mockMvc.perform(get("/resumes/parse-tasks/101")
                        .header("X-User-Type", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.taskId").value(101));
    }

    @Test
    void candidateCannotReadParseStatus() throws Exception {
        mockMvc.perform(get("/resumes/1/parse-status")
                        .header("X-User-Type", "1"))
                .andExpect(status().isForbidden());
    }
}