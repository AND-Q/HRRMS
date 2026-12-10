package com.hrrms.resume.parse;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 技能别名归一化。
 */
@Component
public class SkillNormalizer {

    private static final Map<String, String> ALIASES = new LinkedHashMap<>();

    static {
        alias("Spring Boot", "springboot", "spring boot");
        alias("Spring Cloud", "springcloud", "spring cloud");
        alias("Spring AI", "springai", "spring ai");
        alias("Python", "py", "python3", "python");
        alias("Java", "java8", "java17", "java21", "java");
        alias("JavaScript", "js", "javascript");
        alias("TypeScript", "ts", "typescript");
        alias("Vue.js", "vue", "vue3", "vue.js");
        alias("React", "reactjs", "react.js", "react");
        alias("MySQL", "mysql8", "mysql");
        alias("Redis", "redis");
        alias("Kubernetes", "k8s", "kubernetes");
        alias("Docker", "docker");
        alias("PyTorch", "pytorch");
        alias("LangChain", "langchain");
        alias("FastAPI", "fastapi");
        alias("MyBatis-Plus", "mybatis-plus", "mybatisplus");
    }

    private static void alias(String canonical, String... keys) {
        for (String key : keys) {
            ALIASES.put(normalizeKey(key), canonical);
        }
    }

    /**
     * 按顺序归一化、去重；未命中映射表的技能保留原样。
     */
    public List<String> normalize(List<String> rawSkills) {
        if (rawSkills == null || rawSkills.isEmpty()) {
            return new ArrayList<>();
        }
        LinkedHashSet<String> result = new LinkedHashSet<>();
        for (String raw : rawSkills) {
            if (raw == null) {
                continue;
            }
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String canonical = ALIASES.get(normalizeKey(trimmed));
            result.add(canonical != null ? canonical : trimmed);
        }
        return new ArrayList<>(result);
    }

    private static String normalizeKey(String value) {
        return value.toLowerCase(Locale.ROOT)
                .replaceAll("[\\s._-]+", "")
                .replaceAll("^[\\p{Punct}]+|[\\p{Punct}]+$", "");
    }
}