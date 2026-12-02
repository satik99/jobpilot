package com.satik99.jobpilot.match;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.satik99.jobpilot.IntegrationTest;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

class MatchIntegrationTest extends IntegrationTest {

    private static final String RESUME_TEXT =
            "Backend engineer skilled in Python, PostgreSQL, Docker and REST APIs with LLM experience.";

    /** Fake embeddings: texts mentioning Python point one way, everything else another. */
    @BeforeEach
    void fakeEmbeddings() {
        when(embeddingService.embed(anyString())).thenAnswer(inv -> {
            float[] v = new float[1536];
            v[((String) inv.getArgument(0)).contains("Python") ? 0 : 1] = 1f;
            return v;
        });
    }

    @Test
    void scoresSkillsAndRanksJobsWithPgvector() throws Exception {
        String token = registerUser();
        long resumeId = uploadResume(token);
        long javaJob = createApplication(token, """
                {"company":"JavaCo","roleTitle":"Java Dev","jobDescription":"Requirements: Java, Spring Boot, Docker"}
                """);
        long aiJob = createApplication(token, """
                {"company":"AiCo","roleTitle":"AI Engineer","jobDescription":"Requirements: Python, LLMs, Docker"}
                """);

        // Has Docker, missing Java + Spring Boot → 1 of 3 = 33
        mvc.perform(post("/api/applications/" + javaJob + "/match").header(AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"resumeId\":" + resumeId + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.skillScore").value(33))
                .andExpect(jsonPath("$.semanticScore").value(0))
                .andExpect(jsonPath("$.missingRequired", contains("Java", "Spring Boot")))
                .andExpect(jsonPath("$.summary", containsString("1 of 3 required"))); // AI mocked → rule-based fallback

        // pgvector ranking: the Python job points the same way as the resume → first, 100%
        mvc.perform(get("/api/resumes/" + resumeId + "/best-matches").header(AUTHORIZATION, bearer(token)))
                .andExpect(jsonPath("$[0].applicationId").value(aiJob))
                .andExpect(jsonPath("$[0].similarity").value(100))
                .andExpect(jsonPath("$[1].applicationId").value(javaJob));
    }

    @Test
    void cannotMatchWithSomeoneElsesResume() throws Exception {
        String victim = registerUser();
        String attacker = registerUser();
        long victimResume = uploadResume(victim);
        long attackerJob = createApplication(attacker, """
                {"company":"X","roleTitle":"Y","jobDescription":"Requirements: Java"}
                """);

        mvc.perform(post("/api/applications/" + attackerJob + "/match").header(AUTHORIZATION, bearer(attacker))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"resumeId\":" + victimResume + "}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsFilesThatAreNotPdfs() throws Exception {
        String token = registerUser();
        mvc.perform(multipart("/api/resumes")
                        .file(new MockMultipartFile("file", "fake.pdf", "application/pdf", "hello".getBytes()))
                        .header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isBadRequest());
    }

    private long uploadResume(String token) throws Exception {
        String body = mvc.perform(multipart("/api/resumes")
                        .file(new MockMultipartFile("file", "cv.pdf", "application/pdf", pdf(RESUME_TEXT)))
                        .header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return readId(body);
    }

    /** Builds a real one-page PDF in memory with PDFBox. */
    private static byte[] pdf(String text) throws IOException {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                cs.newLineAtOffset(40, 700);
                cs.showText(text);
                cs.endText();
            }
            doc.save(out);
            return out.toByteArray();
        }
    }
}