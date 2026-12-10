package com.hrrms.resume.parse;

import com.hrrms.resume.dto.ResumeData;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 结构化结果校验 + 业务规则归一化。
 */
@Component
@RequiredArgsConstructor
public class ResumeSchemaValidator {

    private static final Set<String> ALLOWED_DEGREES =
            Set.of("PHD", "MASTER", "BACHELOR", "ASSOCIATE", "HIGH_SCHOOL", "OTHER");

    private final Validator validator;

    /**
     * 执行 Bean Validation + 业务规则校验；会顺手补默认值/归一化学历。
     *
     * @return 错误列表，空表示通过
     */
    public List<String> validate(ResumeData data) {
        List<String> errors = new ArrayList<>();
        if (data == null) {
            errors.add("结构化结果为空");
            return errors;
        }

        if (data.getEducations() == null) {
            data.setEducations(new ArrayList<>());
        }
        if (data.getExperiences() == null) {
            data.setExperiences(new ArrayList<>());
        }
        if (data.getProjects() == null) {
            data.setProjects(new ArrayList<>());
        }
        if (data.getSkills() == null) {
            data.setSkills(new ArrayList<>());
        }
        if (data.getYearsOfExperience() == null) {
            data.setYearsOfExperience(0.0);
        }
        data.setHighestDegree(normalizeDegree(data.getHighestDegree()));

        Set<ConstraintViolation<ResumeData>> violations = validator.validate(data);
        for (ConstraintViolation<ResumeData> violation : violations) {
            errors.add(violation.getPropertyPath() + ": " + violation.getMessage());
        }

        if (data.getEducations().isEmpty()
                && data.getExperiences().isEmpty()
                && data.getProjects().isEmpty()
                && data.getSkills().isEmpty()) {
            errors.add("教育、工作、项目、技能不能全部为空");
        }
        return errors;
    }

    /**
     * 中英文学历 -> 受控枚举。
     */
    public static String normalizeDegree(String degree) {
        if (degree == null || degree.isBlank()) {
            return "OTHER";
        }
        String value = degree.trim().toUpperCase(Locale.ROOT);
        if (value.contains("博士") || value.contains("PHD") || value.contains("PH.D")) {
            return "PHD";
        }
        if (value.contains("硕士") || value.contains("研究生") || value.contains("MASTER")) {
            return "MASTER";
        }
        if (value.contains("本科") || value.contains("学士") || value.contains("BACHELOR")) {
            return "BACHELOR";
        }
        if (value.contains("大专") || value.contains("专科") || value.contains("ASSOCIATE")) {
            return "ASSOCIATE";
        }
        if (value.contains("高中") || value.contains("HIGH_SCHOOL") || value.contains("HIGH SCHOOL")) {
            return "HIGH_SCHOOL";
        }
        return ALLOWED_DEGREES.contains(value) ? value : "OTHER";
    }
}