package com.hrrms.resume.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrrms.resume.dto.ResumeData;
import com.hrrms.resume.entity.LlmCallLog;
import com.hrrms.resume.mapper.LlmCallLogMapper;
import com.hrrms.resume.parse.ParseContext;
import com.hrrms.resume.parse.ParseErrorCode;
import com.hrrms.resume.parse.ParseProperties;
import com.hrrms.resume.parse.ResumeParseException;
import com.hrrms.resume.parse.ResumeSchemaValidator;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.DefaultUsage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeepSeekParserServiceTest {

    private static final String VALID_JSON = """
            {
              "applicantName": "张三",
              "phoneNumber": "13800000001",
              "email": "test@example.com",
              "highestDegree": "本科",
              "yearsOfExperience": 1.0,
              "educations": [{"school":"示例大学","major":"计算机","degree":"本科","period":"2022-2026"}],
              "experiences": [],
              "projects": [],
              "skills": ["Java", "Spring Boot"]
            }
            """;

    private ChatModel chatModel;
    private LlmCallLogMapper logMapper;
    private DeepSeekParserService service;
    private ParseContext context;

    @BeforeEach
    void setUp() {
        chatModel = mock(ChatModel.class);
        logMapper = mock(LlmCallLogMapper.class);
        ResumeSchemaValidator validator = new ResumeSchemaValidator(
                Validation.buildDefaultValidatorFactory().getValidator());
        ParseProperties properties = new ParseProperties();
        properties.setMaxRepairAttempts(2);
        service = new DeepSeekParserService(
                chatModel, new ObjectMapper(), logMapper, validator, properties);
        context = new ParseContext("trace-1", 1L, 2L);
    }

    @Test
    void firstCallSucceedsWithStructuredOptionsAndLog() {
        when(chatModel.call(any(Prompt.class))).thenReturn(response(VALID_JSON));

        ResumeData data = service.parseResumeText("张三 本科 Java", context);

        assertThat(data.getApplicantName()).isEqualTo("张三");
        assertThat(data.getHighestDegree()).isEqualTo("BACHELOR");

        ArgumentCaptor<Prompt> promptCaptor = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel).call(promptCaptor.capture());
        Prompt prompt = promptCaptor.getValue();
        assertThat(prompt.getContents()).contains("<resume_content>");
        OpenAiChatOptions options = (OpenAiChatOptions) prompt.getOptions();
        assertThat(options.getTemperature()).isEqualTo(0.0);
        assertThat(options.getResponseFormat()).isNotNull();
        assertThat(options.getResponseFormat().getType())
                .isEqualTo(org.springframework.ai.openai.api.ResponseFormat.Type.JSON_OBJECT);

        ArgumentCaptor<LlmCallLog> logCaptor = ArgumentCaptor.forClass(LlmCallLog.class);
        verify(logMapper).insert(logCaptor.capture());
        LlmCallLog log = logCaptor.getValue();
        assertThat(log.getRepairAttempt()).isZero();
        assertThat(log.getSuccess()).isTrue();
        assertThat(log.getScene()).isEqualTo("RESUME_PARSE");
        assertThat(log.getInputTokens()).isEqualTo(100);
        assertThat(log.getOutputTokens()).isEqualTo(50);
    }

    @Test
    void invalidFirstOutputTriggersSelfRepairAndLogsTwice() {
        when(chatModel.call(any(Prompt.class)))
                .thenReturn(response("""
                        {"applicantName":"", "skills":["Java"]}
                        """), response(VALID_JSON));

        ResumeData data = service.parseResumeText("张三 本科 Java", context);

        assertThat(data.getApplicantName()).isEqualTo("张三");
        ArgumentCaptor<LlmCallLog> captor = ArgumentCaptor.forClass(LlmCallLog.class);
        verify(logMapper, times(2)).insert(captor.capture());
        List<LlmCallLog> logs = captor.getAllValues();
        assertThat(logs.get(0).getSuccess()).isFalse();
        assertThat(logs.get(0).getRepairAttempt()).isZero();
        assertThat(logs.get(0).getScene()).isEqualTo("RESUME_PARSE");
        assertThat(logs.get(1).getSuccess()).isTrue();
        assertThat(logs.get(1).getRepairAttempt()).isEqualTo(1);
        assertThat(logs.get(1).getScene()).isEqualTo("SELF_REPAIR");
    }

    @Test
    void exhaustedRepairThrowsRetryableExceptionAndLogsThreeFailures() {
        when(chatModel.call(any(Prompt.class)))
                .thenReturn(response("not-json"), response("not-json"), response("not-json"));

        assertThatThrownBy(() -> service.parseResumeText("张三 本科 Java", context))
                .isInstanceOf(ResumeParseException.class)
                .satisfies(e -> assertThat(((ResumeParseException) e).isRetryable()).isTrue());

        ArgumentCaptor<LlmCallLog> captor = ArgumentCaptor.forClass(LlmCallLog.class);
        verify(logMapper, times(3)).insert(captor.capture());
        assertThat(captor.getAllValues()).allMatch(log -> !log.getSuccess());
    }

    @Test
    void chatModelFailureThrowsRetryableWithoutSelfRepair() {
        when(chatModel.call(any(Prompt.class)))
                .thenThrow(new RuntimeException("request timeout"));

        assertThatThrownBy(() -> service.parseResumeText("张三 本科 Java", context))
                .isInstanceOf(ResumeParseException.class)
                .satisfies(e -> {
                    ResumeParseException ex = (ResumeParseException) e;
                    assertThat(ex.isRetryable()).isTrue();
                    assertThat(ex.getErrorCode()).isEqualTo(ParseErrorCode.LLM_TIMEOUT);
                });

        verify(chatModel, times(1)).call(any(Prompt.class));
        ArgumentCaptor<LlmCallLog> captor = ArgumentCaptor.forClass(LlmCallLog.class);
        verify(logMapper, times(1)).insert(captor.capture());
        LlmCallLog log = captor.getValue();
        assertThat(log.getSuccess()).isFalse();
        assertThat(log.getRepairAttempt()).isZero();
        assertThat(log.getErrorType()).isEqualTo(ParseErrorCode.LLM_TIMEOUT);
    }

    private ChatResponse response(String text) {
        ChatResponseMetadata metadata = ChatResponseMetadata.builder()
                .model("deepseek-chat")
                .usage(new DefaultUsage(100, 50, 150))
                .build();
        return new ChatResponse(List.of(new Generation(new AssistantMessage(text))), metadata);
    }
}