package com.satik99.jobpilot;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.satik99.jobpilot.ai.AiFeedbackWriter;
import com.satik99.jobpilot.ai.EmbeddingService;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest(properties = "spring.ai.openai.api-key=test-key")
@AutoConfigureMockMvc
public abstract class IntegrationTest {

    // One real Postgres+pgvector for the whole test run, started once
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(
            DockerImageName.parse("pgvector/pgvector:pg16").asCompatibleSubstituteFor("postgres"));

    static {
        POSTGRES.start();
    }

    @Autowired
    protected MockMvc mvc;

    // No real OpenAI calls in tests
    @MockitoBean
    protected EmbeddingService embeddingService;

    @MockitoBean
    protected AiFeedbackWriter feedbackWriter;

    /** Registers a fresh user (unique email) and returns their JWT. */
    protected String registerUser() throws Exception {
        String email = "user-" + UUID.randomUUID() + "@test.com";
        String body = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Password123","fullName":"Test User"}
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }

    /** Creates an application and returns its id. */
    protected long createApplication(String token, String body) throws Exception {
        String response = mvc.perform(post("/api/applications")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return readId(response);
    }

    /** Reads "id" from a JSON response. */
    protected static long readId(String json) {
        Number id = JsonPath.read(json, "$.id");
        return id.longValue();
    }

    protected static String bearer(String token) {
        return "Bearer " + token;
    }
}