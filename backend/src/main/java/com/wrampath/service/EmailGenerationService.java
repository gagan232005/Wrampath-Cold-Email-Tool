package com.wrampath.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wrampath.dto.EmailDraftResponse;
import com.wrampath.dto.EmailGenerateRequest;
import com.wrampath.dto.EmailUpdateRequest;
import com.wrampath.entity.*;
import com.wrampath.exception.ApiException;
import com.wrampath.repository.EmailDraftRepository;
import com.wrampath.repository.FounderRepository;
import com.wrampath.security.CurrentUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class EmailGenerationService {

    private static final Logger log = LoggerFactory.getLogger(EmailGenerationService.class);

    private final EmailDraftRepository emailDraftRepository;
    private final FounderRepository founderRepository;
    private final UserProfileService userProfileService;
    private final MatchingService matchingService;
    private final CurrentUserService currentUserService;
    private final ObjectMapper objectMapper;

    private final String geminiApiKey;
    private final String geminiModel;
    private final int aiTimeoutSeconds;
    private final String ollamaBaseUrl;
    private final String ollamaModel;
    private final int ollamaTimeoutSeconds;

    public EmailGenerationService(EmailDraftRepository emailDraftRepository,
                                  FounderRepository founderRepository,
                                  UserProfileService userProfileService,
                                  MatchingService matchingService,
                                  CurrentUserService currentUserService,
                                  ObjectMapper objectMapper,
                                  @Value("${wrampath.gemini.api-key:}") String geminiApiKey,
                                  @Value("${wrampath.gemini.model:gemini-2.5-flash}") String geminiModel,
                                  @Value("${wrampath.gemini.timeout-seconds:25}") int aiTimeoutSeconds,
                                  @Value("${wrampath.ollama.base-url:http://localhost:11434}") String ollamaBaseUrl,
                                  @Value("${wrampath.ollama.model:llama3.1:latest}") String ollamaModel,
                                  @Value("${wrampath.ollama.timeout-seconds:90}") int ollamaTimeoutSeconds) {
        this.emailDraftRepository = emailDraftRepository;
        this.founderRepository = founderRepository;
        this.userProfileService = userProfileService;
        this.matchingService = matchingService;
        this.currentUserService = currentUserService;
        this.objectMapper = objectMapper;
        this.geminiApiKey = geminiApiKey;
        this.geminiModel = geminiModel;
        this.aiTimeoutSeconds = aiTimeoutSeconds;
        this.ollamaBaseUrl = ollamaBaseUrl;
        this.ollamaModel = ollamaModel;
        this.ollamaTimeoutSeconds = ollamaTimeoutSeconds;
    }

    @Transactional
    public EmailDraftResponse generateForFounder(Long founderId, EmailGenerateRequest request) {
        User user = currentUserService.getCurrentUser();
        UserProfile profile = userProfileService.getOrCreateProfileEntity(user);
        Founder founder = founderRepository.findById(founderId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Founder not found: " + founderId));
        Startup startup = founder.getStartup();

        EmailTone tone = request != null && request.getTone() != null ? request.getTone() : EmailTone.PROFESSIONAL;
        String customFocus = request != null ? request.getCustomFocus() : null;
        MatchingService.MatchBreakdown match = matchingService.computeMatchBreakdown(profile, founder, startup);

        GeneratedContent generated = generateContent(profile, founder, startup, match, tone, customFocus);

        EmailDraft draft = new EmailDraft();
        draft.setUser(user);
        draft.setFounder(founder);
        draft.setStartup(startup);
        draft.setTone(tone);
        draft.setSubject(generated.subject);
        draft.setBody(generated.body);
        draft.setAiModelUsed(generated.modelUsed);
        draft.setGenerationMode(generated.mode);
        draft.setApproved(false);

        return toResponse(emailDraftRepository.save(draft));
    }

    @Transactional(readOnly = true)
    public List<EmailDraftResponse> listDrafts() {
        User user = currentUserService.getCurrentUser();
        return emailDraftRepository.findByUserIdOrderByUpdatedAtDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EmailDraftResponse getDraft(Long id) {
        User user = currentUserService.getCurrentUser();
        EmailDraft draft = emailDraftRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Email draft not found: " + id));
        return toResponse(draft);
    }

    @Transactional
    public EmailDraftResponse updateDraft(Long id, EmailUpdateRequest request) {
        User user = currentUserService.getCurrentUser();
        EmailDraft draft = emailDraftRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Email draft not found: " + id));
        draft.setSubject(request.getSubject().trim());
        draft.setBody(request.getBody().trim());
        if (request.getTone() != null) {
            draft.setTone(request.getTone());
        }
        if (request.getApproved() != null) {
            draft.setApproved(request.getApproved());
        }
        return toResponse(emailDraftRepository.save(draft));
    }

    @Transactional
    public EmailDraftResponse regenerateDraft(Long id, EmailGenerateRequest request) {
        User user = currentUserService.getCurrentUser();
        EmailDraft draft = emailDraftRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Email draft not found: " + id));

        UserProfile profile = userProfileService.getOrCreateProfileEntity(user);
        Founder founder = draft.getFounder();
        Startup startup = draft.getStartup();
        EmailTone tone = request != null && request.getTone() != null ? request.getTone() : draft.getTone();
        String customFocus = request != null ? request.getCustomFocus() : null;

        MatchingService.MatchBreakdown match = matchingService.computeMatchBreakdown(profile, founder, startup);
        GeneratedContent generated = generateContent(profile, founder, startup, match, tone, customFocus);

        draft.setTone(tone);
        draft.setSubject(generated.subject);
        draft.setBody(generated.body);
        draft.setAiModelUsed(generated.modelUsed);
        draft.setGenerationMode(generated.mode);
        draft.setApproved(false);

        return toResponse(emailDraftRepository.save(draft));
    }

    public boolean isOllamaAvailable() {
        HttpURLConnection conn = null;
        try {
            URL endpoint = URI.create(ollamaBaseUrl.replaceAll("/+$", "") + "/api/tags").toURL();
            conn = (HttpURLConnection) endpoint.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(2000);
            conn.setReadTimeout(2000);
            return conn.getResponseCode() == 200;
        } catch (Exception ex) {
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private GeneratedContent generateContent(UserProfile profile,
                                             Founder founder,
                                             Startup startup,
                                             MatchingService.MatchBreakdown match,
                                             EmailTone tone,
                                             String customFocus) {
        GeneratedContent ollamaResult = generateWithOllama(
                profile, founder, startup, match, tone, customFocus
        );
        if (ollamaResult != null) {
            return ollamaResult;
        }
        HttpURLConnection conn = null;
        try {
            if (geminiApiKey == null || geminiApiKey.isBlank()) {
                throw new IllegalStateException("Gemini API key is not configured");
            }

            String prompt = buildPrompt(profile, founder, startup, match, tone, customFocus)
                    + "\\nReturn only a valid JSON object with string fields subject and body. Do not use Markdown fences.";
            Map<String, Object> part = Map.of("text", prompt);
            Map<String, Object> content = Map.of("parts", List.of(part));
            Map<String, Object> generationConfig = Map.of(
                    "temperature", 0.4,
                    "responseMimeType", "application/json"
            );
            Map<String, Object> payload = Map.of(
                    "contents", List.of(content),
                    "generationConfig", generationConfig
            );

            String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/"
                    + URLEncoder.encode(geminiModel, StandardCharsets.UTF_8)
                    + ":generateContent?key="
                    + URLEncoder.encode(geminiApiKey, StandardCharsets.UTF_8);
            conn = (HttpURLConnection) URI.create(endpoint).toURL().openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(Math.min(5000, aiTimeoutSeconds * 1000));
            conn.setReadTimeout(aiTimeoutSeconds * 1000);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            byte[] jsonBytes = objectMapper.writeValueAsBytes(payload);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBytes);
            }

            int code = conn.getResponseCode();
            InputStream responseStream = code >= 200 && code < 300
                    ? conn.getInputStream() : conn.getErrorStream();
            JsonNode root;
            try (InputStream is = responseStream) {
                root = objectMapper.readTree(is);
            }
            if (code >= 200 && code < 300) {
                String raw = root.path("candidates").path(0).path("content")
                        .path("parts").path(0).path("text").asText("");
                raw = raw.replaceAll("(?s)^\\s*```(?:json)?\\s*", "")
                         .replaceAll("\\s*```\\s*$", "").trim();
                JsonNode parsed = objectMapper.readTree(raw);
                String subject = parsed.path("subject").asText("").trim();
                String body = parsed.path("body").asText("").trim();
                if (!subject.isEmpty() && !body.isEmpty()) {
                    return new GeneratedContent(subject, body, geminiModel, GenerationMode.GEMINI);
                }
            }
            log.warn("Gemini API returned HTTP {}. Using deterministic fallback.", code);
        } catch (Exception ex) {
            log.warn("Gemini generation failed ({}). Using deterministic Java fallback.", ex.getMessage());
        } finally {
            if (conn != null) conn.disconnect();
        }
        return generateFallback(profile, founder, startup, match, tone, customFocus);
    }

    private GeneratedContent generateWithOllama(UserProfile profile,
                                                Founder founder,
                                                Startup startup,
                                                MatchingService.MatchBreakdown match,
                                                EmailTone tone,
                                                String customFocus) {
        HttpURLConnection conn = null;
        try {
            String prompt = buildPrompt(profile, founder, startup, match, tone, customFocus)
                    + "\nReturn only a valid JSON object with string fields subject and body. Do not use Markdown fences.";
            Map<String, Object> payload = Map.of(
                    "model", ollamaModel,
                    "prompt", prompt,
                    "stream", false,
                    "format", "json",
                    "options", Map.of("temperature", 0.4)
            );
            URL endpoint = URI.create(
                    ollamaBaseUrl.replaceAll("/+$", "") + "/api/generate"
            ).toURL();
            conn = (HttpURLConnection) endpoint.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(ollamaTimeoutSeconds * 1000);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            byte[] jsonBytes = objectMapper.writeValueAsBytes(payload);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBytes);
            }
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                log.warn("Ollama returned HTTP {}. Trying Gemini or Java fallback.", code);
                return null;
            }
            JsonNode root;
            try (InputStream is = conn.getInputStream()) {
                root = objectMapper.readTree(is);
            }
            String raw = root.path("response").asText("").trim();
            raw = raw.replaceAll("(?s)^\\s*```(?:json)?\\s*", "")
                     .replaceAll("\\s*```\\s*$", "").trim();
            JsonNode parsed = objectMapper.readTree(raw);
            String subject = parsed.path("subject").asText("").trim();
            String body = parsed.path("body").asText("").trim();
            if (!subject.isEmpty() && !body.isEmpty()) {
                log.info("Email generated successfully using Ollama model {}", ollamaModel);
                return new GeneratedContent(subject, body, ollamaModel, GenerationMode.OLLAMA);
            }
            log.warn("Ollama returned incomplete email content. Trying fallback.");
        } catch (Exception ex) {
            log.warn("Ollama generation failed ({}). Trying Gemini or Java fallback.", ex.getMessage());
        } finally {
            if (conn != null) conn.disconnect();
        }
        return null;
    }
    private String buildPrompt(UserProfile profile,
                               Founder founder,
                               Startup startup,
                               MatchingService.MatchBreakdown match,
                               EmailTone tone,
                               String customFocus) {
        String toneInstruction = switch (tone) {
            case FRIENDLY -> "Warm, conversational, yet respectful startup tone.";
            case SHORT_AND_DIRECT -> "Concise, high-signal, punchy (80-105 words) with zero fluff.";
            case PROFESSIONAL -> "Polished, crisp, professional cold outreach tone (100-140 words).";
        };

        String skills = profile.getSkills().stream().map(UserSkill::getSkillName).limit(8).reduce((a, b) -> a + ", " + b).orElse("Not specified");
        String projects = profile.getProjects().stream().map(p -> p.getTitle() + (p.getTechnologies() != null ? " (" + p.getTechnologies() + ")" : "")).limit(2).reduce((a, b) -> a + "; " + b).orElse("None listed");

        return """
                You are an AI assistant helping a candidate write an honest, personalized cold email to an Indian startup founder.
                STRICT SAFETY RULES:
                1. ONLY use facts explicitly provided below.
                2. NEVER invent shared alumni ties, mutual connections, past employers, or founder achievements.
                3. If no shared connection exists, write an honest, relevant introduction based on the startup's domain/tech.
                4. Word count MUST be between 80 and 150 words.
                5. Return ONLY valid JSON with two keys: "subject" and "body".

                TONE: %s

                CANDIDATE FACTS:
                - Name: %s
                - Education: %s, %s, %s (Graduating: %s)
                - Skills: %s
                - Experience/Internships: %s
                - Projects: %s
                - Target Roles: %s

                FOUNDER & STARTUP FACTS:
                - Founder: %s (%s)
                - Founder Background: %s
                - Startup: %s (%s, %s)
                - Startup Description: %s
                - Verified Match Insights: Shared skills=[%s], Relevant projects=[%s], Industry note=[%s]
                - Custom Focus: %s
                """.formatted(
                toneInstruction,
                profile.getFullName(),
                nonNull(profile.getDegree(), "Degree not listed"),
                nonNull(profile.getBranch(), "Branch not listed"),
                nonNull(profile.getCollege(), "College not listed"),
                profile.getGraduationYear() != null ? profile.getGraduationYear().toString() : "N/A",
                skills,
                nonNull(profile.getWorkExperience(), nonNull(profile.getInternships(), "Fresher / Early career")),
                projects,
                nonNull(profile.getPreferredJobRoles(), "Software / Product roles"),
                founder.getFounderName(),
                founder.getDesignation(),
                nonNull(founder.getBackground(), "Founder profile"),
                startup.getName(),
                startup.getIndustry(),
                startup.getLocation(),
                startup.getDescription(),
                String.join(", ", match.sharedSkills),
                String.join("; ", match.relevantProjects),
                nonNull(match.industryConnection, startup.getIndustry()),
                nonNull(customFocus, "General outreach for engineering/product opportunities")
        );
    }

    public GeneratedContent generateFallback(UserProfile profile,
                                             Founder founder,
                                             Startup startup,
                                             MatchingService.MatchBreakdown match,
                                             EmailTone tone,
                                             String customFocus) {
        String firstName = founder.getFounderName().split("\\s+")[0];
        String candidateName = profile.getFullName();
        String role = firstItem(profile.getPreferredJobRoles(), "Software Engineer");
        String eduPart = buildEducationPhrase(profile);
        String skillPhrase = !match.sharedSkills.isEmpty()
                ? String.join(", ", match.sharedSkills.stream().limit(3).toList())
                : firstItem(profile.getProgrammingLanguages(), "software engineering");
        String projectPhrase = !match.relevantProjects.isEmpty()
                ? "Recently, I built " + match.relevantProjects.get(0) + ", which aligns closely with the technical work at " + startup.getName() + "."
                : "I have been building hands-on projects with " + skillPhrase + " and following " + startup.getName() + "'s work in " + startup.getIndustry() + ".";
        String focusNote = (customFocus != null && !customFocus.isBlank()) ? " " + customFocus.trim() : "";

        String subject;
        String body;

        switch (tone) {
            case FRIENDLY -> {
                subject = "Inspired by " + startup.getName() + "'s " + startup.getIndustry() + " journey â€” " + role + " inquiry";
                body = String.format(
                        "Hi %s,\n\n" +
                        "Hope your week is going well! I am %s, %s, and I have been closely following how %s is building in the %s space from %s.\n\n" +
                        "With hands-on experience in %s, I would love to contribute as a %s. %s%s\n\n" +
                        "If your team has openings or upcoming projects where my background could be helpful, I would be grateful for a brief 10-minute chat or a pointer to the right team member.\n\n" +
                        "Warm regards,\n%s",
                        firstName, candidateName, eduPart, startup.getName(), startup.getIndustry(), startup.getLocation(),
                        skillPhrase, role, projectPhrase, focusNote, candidateName
                );
            }
            case SHORT_AND_DIRECT -> {
                subject = role + " interest at " + startup.getName() + " (" + skillPhrase + ")";
                body = String.format(
                        "Hi %s,\n\n" +
                        "I am %s, %s, reaching out regarding %s opportunities at %s.\n\n" +
                        "My core stack includes %s. %s%s\n\n" +
                        "Would you be open to a quick 10-minute conversation or connecting me with your hiring lead?\n\n" +
                        "Best,\n%s",
                        firstName, candidateName, eduPart, role, startup.getName(),
                        skillPhrase, projectPhrase, focusNote, candidateName
                );
            }
            default -> {
                subject = "Application / Outreach: " + role + " aligned with " + startup.getName() + "'s stack";
                body = String.format(
                        "Dear %s,\n\n" +
                        "I am %s, %s. I am writing to express my strong interest in contributing to %s as a %s.\n\n" +
                        "I have been following %s's work in %s (%s) and noticed clear alignment with my background in %s. %s%s\n\n" +
                        "I would welcome the opportunity to share my resume and discuss how I can add value to your engineering or product roadmap. Thank you for your time and consideration.\n\n" +
                        "Sincerely,\n%s",
                        firstName, candidateName, eduPart, startup.getName(), role,
                        startup.getName(), startup.getIndustry(), startup.getLocation(), skillPhrase, projectPhrase, focusNote, candidateName
                );
            }
        }

        return new GeneratedContent(subject, body, "wrampath-rule-template-v1", GenerationMode.FALLBACK);
    }

    private String buildEducationPhrase(UserProfile p) {
        if (p.getDegree() != null && !p.getDegree().isBlank() && p.getCollege() != null && !p.getCollege().isBlank()) {
            return "a " + p.getDegree() + (p.getBranch() != null ? " (" + p.getBranch() + ")" : "") + " student/graduate from " + p.getCollege();
        }
        if (p.getCollege() != null && !p.getCollege().isBlank()) {
            return "a graduate from " + p.getCollege();
        }
        return "an aspiring software and product builder";
    }

    private String firstItem(String commaList, String fallback) {
        if (commaList == null || commaList.isBlank()) return fallback;
        String[] parts = commaList.split(",");
        return parts[0].trim().isEmpty() ? fallback : parts[0].trim();
    }

    private String nonNull(String val, String fallback) {
        return (val == null || val.isBlank()) ? fallback : val.trim();
    }

    public EmailDraftResponse toResponse(EmailDraft d) {
        EmailDraftResponse r = new EmailDraftResponse();
        r.setId(d.getId());
        r.setFounderId(d.getFounder().getId());
        r.setFounderName(d.getFounder().getFounderName());
        r.setFounderDesignation(d.getFounder().getDesignation());
        r.setFounderPublicEmail(d.getFounder().getPublicEmail());
        r.setFounderVerificationStatus(d.getFounder().getVerificationStatus().name());
        r.setStartupId(d.getStartup().getId());
        r.setStartupName(d.getStartup().getName());
        r.setStartupIndustry(d.getStartup().getIndustry());
        r.setTone(d.getTone().name());
        r.setSubject(d.getSubject());
        r.setBody(d.getBody());
        r.setAiModelUsed(d.getAiModelUsed());
        r.setGenerationMode(d.getGenerationMode().name());
        r.setApproved(d.isApproved());
        int wc = d.getBody() == null || d.getBody().isBlank() ? 0 : d.getBody().trim().split("\\s+").length;
        r.setWordCount(wc);
        r.setCreatedAt(d.getCreatedAt());
        r.setUpdatedAt(d.getUpdatedAt());
        return r;
    }

    public static class GeneratedContent {
        public final String subject;
        public final String body;
        public final String modelUsed;
        public final GenerationMode mode;

        public GeneratedContent(String subject, String body, String modelUsed, GenerationMode mode) {
            this.subject = subject;
            this.body = body;
            this.modelUsed = modelUsed;
            this.mode = mode;
        }
    }
}
