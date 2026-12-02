package com.satik99.jobpilot.application;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.satik99.jobpilot.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class ApplicationIntegrationTest extends IntegrationTest {

    @Test
    void statusChangesAreRecordedInTimeline() throws Exception {
        String token = registerUser();
        long id = createApplication(token, """
                {"company":"Google","roleTitle":"Backend Engineer","status":"APPLIED"}
                """);

        mvc.perform(patch("/api/applications/" + id + "/status").header(AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"status":"INTERVIEW"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INTERVIEW"))
                .andExpect(jsonPath("$.appliedOn").isNotEmpty());

        mvc.perform(get("/api/applications/" + id + "/timeline").header(AUTHORIZATION, bearer(token)))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].fromStatus").value("APPLIED"))
                .andExpect(jsonPath("$[1].toStatus").value("INTERVIEW"));
    }

    @Test
    void otherUsersCannotReadOrModify() throws Exception {   // IDOR regression test
        String owner = registerUser();
        String attacker = registerUser();
        long id = createApplication(owner, """
                {"company":"Secret Co","roleTitle":"Engineer"}
                """);

        mvc.perform(get("/api/applications/" + id).header(AUTHORIZATION, bearer(attacker)))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/applications/" + id).header(AUTHORIZATION, bearer(attacker))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"company":"Hacked","roleTitle":"X"}
                                """))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/applications/" + id).header(AUTHORIZATION, bearer(attacker)))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/applications").header(AUTHORIZATION, bearer(attacker)))
                .andExpect(jsonPath("$.length()").value(0));

        // Owner's data is untouched
        mvc.perform(get("/api/applications/" + id).header(AUTHORIZATION, bearer(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.company").value("Secret Co"));
    }

    @Test
    void rejectsJavascriptUrlsAndBadSalaryRange() throws Exception {
        String token = registerUser();
        mvc.perform(post("/api/applications").header(AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"company":"X","roleTitle":"Y","jobUrl":"javascript:alert(1)",
                                 "salaryMin":50,"salaryMax":10}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.jobUrl").exists())
                .andExpect(jsonPath("$.errors.salaryRangeValid").exists());
    }
}