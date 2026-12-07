package com.wrampath;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EndToEndApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullColdOutreachUserJourneyWorksEndToEnd() throws Exception {
        // 1. Register
        String regPayload = """
                {
                  "fullName": "Vikram Mehta",
                  "email": "vikram.test@example.com",
                  "password": "Password123!",
                  "confirmPassword": "Password123!"
                }
                """;
        MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(regPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        String token = objectMapper.readTree(regResult.getResponse().getContentAsString()).get("token").asText();

        // 2. Update Profile
        String profilePayload = """
                {
                  "fullName": "Vikram Mehta",
                  "college": "IIIT Hyderabad",
                  "degree": "B.Tech",
                  "branch": "Computer Science",
                  "graduationYear": 2025,
                  "skills": ["Java", "Spring Boot", "React", "AWS", "FinTech"],
                  "programmingLanguages": ["Java", "Python"],
                  "frameworks": ["Spring Boot", "React"],
                  "preferredJobRoles": ["Backend Engineer"],
                  "preferredCities": ["Bengaluru"],
                  "preferredIndustries": ["FinTech", "SaaS"],
                  "projects": [
                    {
                      "title": "Realtime Ledger Service",
                      "description": "Double-entry FinTech ledger using Java and Spring Boot",
                      "technologies": "Java, Spring Boot, MySQL"
                    }
                  ]
                }
                """;
        mockMvc.perform(put("/api/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profilePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileCompletionPct", greaterThanOrEqualTo(70)));

        // 3. Discover Startups (at least 30 seeded)
        mockMvc.perform(get("/api/startups?size=40")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
               .andExpect(jsonPath("$.page.totalElements", greaterThanOrEqualTo(32)));

        // 4. Ranked Founder Matches
        MvcResult matchRes = mockMvc.perform(get("/api/matches?recalculate=true")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(32))))
                .andReturn();

        JsonNode matches = objectMapper.readTree(matchRes.getResponse().getContentAsString());
        long topFounderId = matches.get(0).get("founderId").asLong();

        // 5. Founder detail
        mockMvc.perform(get("/api/founders/" + topFounderId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.founderName").isNotEmpty());

        // 6. Generate Personalized Email (uses fallback cleanly when Ollama unavailable in test)
        MvcResult draftRes = mockMvc.perform(post("/api/emails/generate/" + topFounderId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tone\": \"PROFESSIONAL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subject").isNotEmpty())
                .andExpect(jsonPath("$.body").isNotEmpty())
                .andReturn();

        long draftId = objectMapper.readTree(draftRes.getResponse().getContentAsString()).get("id").asLong();

        // 7. Edit & Approve Email
        mockMvc.perform(put("/api/emails/" + draftId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "subject": "Edited Subject for Outreach",
                                  "body": "Edited personalized body content from Vikram Mehta.",
                                  "tone": "FRIENDLY",
                                  "approved": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.approved").value(true));

        // 8. Safety Test: External founder email MUST be rejected with 403 Forbidden
        mockMvc.perform(post("/api/emails/" + draftId + "/test-send")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "recipientEmail": "founder@externalstartup.com",
                                  "confirmed": true
                                }
                                """))
                .andExpect(status().isForbidden());

        // 9. Test-send to own email records outreach history (even when SMTP is not configured -> FAILED status)
        MvcResult outreachRes = mockMvc.perform(post("/api/emails/" + draftId + "/test-send")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "recipientEmail": "vikram.test@example.com",
                                  "confirmed": true,
                                  "notes": "Self-test verification"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.testModeOnly").value(true))
                .andReturn();

        long outreachId = objectMapper.readTree(outreachRes.getResponse().getContentAsString()).get("id").asLong();

        // 10. Update Outreach Status
        mockMvc.perform(put("/api/outreach/" + outreachId + "/status")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "FOLLOW_UP_REQUIRED",
                                  "notes": "Follow up next week"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FOLLOW_UP_REQUIRED"));

        // 11. Dashboard Stats
        mockMvc.perform(get("/api/dashboard/stats")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStartups", greaterThanOrEqualTo(32)))
                .andExpect(jsonPath("$.emailsGenerated", greaterThanOrEqualTo(1)));
    }
}
