package com.hrrms.resume.parse;

import com.hrrms.resume.dto.ResumeData;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 将结构化对象渲染为旧字段可读文本，保证列表页/视图兼容。
 */
@Component
public class ResumeSummaryFormatter {

    public String formatEducations(List<ResumeData.EducationItem> educations) {
        if (educations == null || educations.isEmpty()) {
            return "";
        }
        return educations.stream()
                .filter(Objects::nonNull)
                .map(e -> joinNonBlank(" ", e.getSchool(), e.getMajor(), e.getDegree(), e.getPeriod()))
                .filter(s -> !s.isBlank())
                .collect(Collectors.joining("\n"));
    }

    public String formatExperiences(List<ResumeData.WorkExperienceItem> experiences,
                                    List<ResumeData.ProjectItem> projects) {
        StringBuilder sb = new StringBuilder();
        if (experiences != null) {
            for (ResumeData.WorkExperienceItem e : experiences) {
                if (e == null) {
                    continue;
                }
                String head = joinNonBlank(" ", e.getCompany(), e.getRole(), e.getPeriod());
                if (!head.isBlank()) {
                    appendLine(sb, head);
                }
                if (e.getSummary() != null && !e.getSummary().isBlank()) {
                    appendLine(sb, e.getSummary().trim());
                }
            }
        }
        if (projects != null) {
            for (ResumeData.ProjectItem p : projects) {
                if (p == null) {
                    continue;
                }
                String projectName = p.getName() == null ? "" : p.getName().trim();
                String projectLabel = projectName.isEmpty() ? "项目" : "项目：" + projectName;
                String head = joinNonBlank(" ", projectLabel, p.getRole(), p.getPeriod());
                if (!head.isBlank()) {
                    appendLine(sb, head);
                }
                if (p.getSummary() != null && !p.getSummary().isBlank()) {
                    appendLine(sb, p.getSummary().trim());
                }
            }
        }
        return sb.toString().trim();
    }

    public String formatSkills(List<String> normalizedSkills) {
        if (normalizedSkills == null || normalizedSkills.isEmpty()) {
            return "";
        }
        return normalizedSkills.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining("、"));
    }

    private static void appendLine(StringBuilder sb, String line) {
        if (sb.length() > 0) {
            sb.append('\n');
        }
        sb.append(line);
    }

    private static String joinNonBlank(String delimiter, String... parts) {
        return java.util.Arrays.stream(parts)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining(delimiter));
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}