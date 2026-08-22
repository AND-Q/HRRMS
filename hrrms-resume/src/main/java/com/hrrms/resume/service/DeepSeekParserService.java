package com.hrrms.resume.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.ResultCode;
import com.hrrms.resume.dto.ResumeData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AI解析服务
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeepSeekParserService {

    private final ChatModel chatModel;
    private final ObjectMapper objectMapper;

    /**
     * 使用AI模型解析简历文本
     *
     * @param resumeText 简历文本内容
     * @return 解析后的简历数据
     */

    public ResumeData parseResumeText(String resumeText) {
        log.info("开始使用AI模型解析简历文本，长度: {}", resumeText.length());
        
        try {
            // 构建提示词
            String prompt = buildPrompt(resumeText);
            
            // 调用OpenAI兼容接口
            Prompt promptObj = new Prompt(prompt);
            String jsonResponse = chatModel.call(promptObj).getResult().getOutput().getText();
            
            // 解析JSON响应
            //直接用 Jackson 的 objectMapper 把字符串转成 Java 对象。
            //使用正则表达式 \\{.*\\} 从返回的文本中提取出大括号包裹的 JSON 片段
            ResumeData resumeData = parseJsonResponse(jsonResponse);
            
            return resumeData;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("AI解析简历失败，异常类型: {}", e.getClass().getSimpleName());
            throw new BusinessException(ResultCode.FILE_PARSE_ERROR);
        }
    }

    /**
     * 构建AI解析提示词
     */
    private String buildPrompt(String text) {
        // 截断过长的文本
        if (text.length() > 30000) {
            text = text.substring(0, 30000) + "\n[文本过长已被截断]";
        }

        return """
                请严格按以下要求从简历文本中提取信息：
                1. 只返回一个标准的 JSON 对象
                2. JSON 结构必须包含以下字段：
                   - applicantName (应聘者姓名)
                   - phoneNumber (联系电话)
                   - educationBackground (教育背景)
                   - workExperience (工作经验)
                   - skills (技能描述)
                3. 如果某个字段无法确定，使用空字符串 ""
                4. 不要包含任何额外解释或文本
                
                简历文本内容：
                """ + text;
    }

    /**
     * 解析JSON响应
     */
    private ResumeData parseJsonResponse(String jsonResponse) {
        try {
            // 尝试直接解析
            return objectMapper.readValue(jsonResponse, ResumeData.class);
        } catch (JsonProcessingException e) {
            log.warn("直接解析JSON失败，尝试提取JSON部分");
            // 如果直接解析失败，尝试提取JSON部分
            return extractJsonFromText(jsonResponse);
        }
    }

    /**
     * 从文本中提取JSON部分
     */
    private ResumeData extractJsonFromText(String text) {
        try {
            if (text == null) {
                throw new BusinessException(ResultCode.FILE_PARSE_ERROR);
            }

            // 使用正则表达式提取JSON部分
            Pattern pattern = Pattern.compile("\\{.*\\}", Pattern.DOTALL);
            Matcher matcher = pattern.matcher(text);

            if (matcher.find()) {
                String jsonContent = matcher.group(0);
                log.info("提取到JSON内容，长度: {}", jsonContent.length());
                return objectMapper.readValue(jsonContent, ResumeData.class);
            } else {
                log.warn("响应中未找到有效的JSON，响应长度: {}", text.length());
                throw new BusinessException(ResultCode.FILE_PARSE_ERROR);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (JsonProcessingException e) {
            log.warn("解析提取的JSON失败");
            throw new BusinessException(ResultCode.FILE_PARSE_ERROR);
        }
    }
}
