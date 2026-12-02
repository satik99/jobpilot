package com.satik99.jobpilot.match;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SkillExtractorTest {

    private final SkillExtractor extractor = new SkillExtractor();

    @Test
    void findsSkillsThroughAliases() {
        assertThat(extractor.find("Built REST APIs in Java with Postgres on k8s"))
                .contains("REST APIs", "Java", "PostgreSQL", "Kubernetes");
    }

    @Test
    void javaDoesNotMatchInsideJavaScript() {
        assertThat(extractor.find("Strong JavaScript skills")).doesNotContain("Java");
    }

    @Test
    void splitsRequiredAndNiceToHave() {
        var job = extractor.fromJobDescription(
                "Requirements:\n- Java, Spring Boot\nNice to have:\n- Kubernetes, Java");
        assertThat(job.required()).containsExactly("Java", "Spring Boot");
        assertThat(job.optional()).containsExactly("Kubernetes");
    }

    @Test
    void weightsNiceToHavesAtHalf() {
        var job = new SkillExtractor.JobSkills(
                new LinkedHashSet<>(List.of("Java", "Docker")), new LinkedHashSet<>(List.of("AWS")));
        var match = SkillMatcher.compare(job, Set.of("Java", "AWS"));
        assertThat(match.coverage()).isEqualTo((1 + 0.5) / 2.5);
        assertThat(match.missingRequired()).containsExactly("Docker");
    }
}