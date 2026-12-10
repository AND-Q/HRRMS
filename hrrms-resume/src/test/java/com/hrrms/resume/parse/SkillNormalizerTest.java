package com.hrrms.resume.parse;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SkillNormalizerTest {

    private final SkillNormalizer normalizer = new SkillNormalizer();

    @Test
    void normalizesAliasesCaseAndKeepsOrderWithoutDuplicates() {
        List<String> result = normalizer.normalize(List.of(
                "springboot", "SpringBoot", "py", "k8s", "java8", "unknown", "java"));

        assertThat(result).containsExactly(
                "Spring Boot", "Python", "Kubernetes", "Java", "unknown");
    }
}