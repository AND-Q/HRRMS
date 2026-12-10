package com.hrrms.resume.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 强类型简历结构化数据（LLM Structured Output）。
 */
@Data
public class ResumeData {

    @NotBlank(message = "应聘者姓名不能为空")
    @JsonProperty("applicantName")
    private String applicantName;

    @JsonProperty("phoneNumber")
    private String phoneNumber;

    @JsonProperty("email")
    private String email;

    /** 受控值：PHD / MASTER / BACHELOR / ASSOCIATE / HIGH_SCHOOL / OTHER */
    @JsonProperty("highestDegree")
    private String highestDegree;

    /** 估算工作年限，应届生为 0.0，范围 0 ~ 60 */
    @DecimalMin("0.0")
    @DecimalMax("60.0")
    @JsonProperty("yearsOfExperience")
    private Double yearsOfExperience;

    @Valid
    @JsonProperty("educations")
    private List<EducationItem> educations = new ArrayList<>();

    @Valid
    @JsonProperty("experiences")
    private List<WorkExperienceItem> experiences = new ArrayList<>();

    @Valid
    @JsonProperty("projects")
    private List<ProjectItem> projects = new ArrayList<>();

    @JsonProperty("skills")
    private List<String> skills = new ArrayList<>();

    @Data
    public static class EducationItem {
        private String school;
        private String major;
        private String degree;
        private String period;
    }

    @Data
    public static class WorkExperienceItem {
        private String company;
        private String role;
        private String period;
        private String summary;
    }

    @Data
    public static class ProjectItem {
        private String name;
        private String role;
        private String period;
        private String summary;
    }
}