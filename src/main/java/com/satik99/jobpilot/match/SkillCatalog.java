package com.satik99.jobpilot.match;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Canonical skill name → lowercase aliases that mean the same thing. */
final class SkillCatalog {

    static final Map<String, List<String>> SKILLS = new LinkedHashMap<>();

    static {
        add("Java", "java");
        add("Spring Boot", "spring boot", "springboot");
        add("Spring Security", "spring security");
        add("JPA/Hibernate", "jpa", "hibernate", "spring data jpa");
        add("Spring AI", "spring ai");
        add("Microservices", "microservices", "microservice");
        add("REST APIs", "rest api", "rest apis", "restful");
        add("GraphQL", "graphql");
        add("Kafka", "kafka");
        add("RabbitMQ", "rabbitmq");
        add("SQL", "sql");
        add("PostgreSQL", "postgresql", "postgres");
        add("MySQL", "mysql");
        add("MongoDB", "mongodb", "mongo");
        add("Redis", "redis");
        add("Elasticsearch", "elasticsearch");
        add("Docker", "docker");
        add("Kubernetes", "kubernetes", "k8s");
        add("AWS", "aws", "amazon web services");
        add("Azure", "azure");
        add("GCP", "gcp", "google cloud");
        add("CI/CD", "ci/cd", "continuous integration");
        add("GitHub Actions", "github actions");
        add("Jenkins", "jenkins");
        add("Git", "git");
        add("Linux", "linux");
        add("JUnit", "junit");
        add("Mockito", "mockito");
        add("Testcontainers", "testcontainers");
        add("Maven", "maven");
        add("Gradle", "gradle");
        add("Python", "python");
        add("JavaScript", "javascript");
        add("TypeScript", "typescript");
        add("Kotlin", "kotlin");
        add("C++", "c++");
        add("C#", "c#");
        add(".NET", ".net", "asp.net", "dotnet");
        add("Go", "golang");
        add("React", "react", "reactjs", "react.js");
        add("Angular", "angular");
        add("Node.js", "node.js", "nodejs");
        add("HTML/CSS", "html", "css");
        add("Machine Learning", "machine learning", "ml");
        add("LLMs", "llm", "llms", "large language model", "large language models");
        add("RAG", "rag", "retrieval augmented generation", "retrieval-augmented generation");
        add("OAuth2", "oauth", "oauth2");
        add("JWT", "jwt");
        add("System Design", "system design");
        add("DSA", "data structures", "algorithms", "dsa");
        add("Multithreading", "multithreading", "multi-threading", "concurrency");
        add("Design Patterns", "design patterns");
        add("Agile", "agile", "scrum");
    }

    private static void add(String name, String... aliases) {
        SKILLS.put(name, List.of(aliases));
    }

    private SkillCatalog() {}
}