
package com.wrampath.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wrampath.dto.OutreachResponse;
import com.wrampath.dto.TestSendRequest;
import com.wrampath.entity.*;
import com.wrampath.exception.ApiException;
import com.wrampath.repository.EmailDraftRepository;
import com.wrampath.repository.OutreachHistoryRepository;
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
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class EmailSendingService {

    private static final Logger log =
            LoggerFactory.getLogger(EmailSendingService.class);

    private final EmailDraftRepository emailDraftRepository;
    private final OutreachHistoryRepository outreachHistoryRepository;
    private final CurrentUserService currentUserService;
    private final OutreachService outreachService;
    private final ObjectMapper objectMapper;

    private final boolean testMode;
    private final String resendApiKey;
    private final String resendFrom;
    private final String resendTestRecipient;

    public EmailSendingService(
            EmailDraftRepository emailDraftRepository,
            OutreachHistoryRepository outreachHistoryRepository,
            CurrentUserService currentUserService,
            OutreachService outreachService,
            ObjectMapper objectMapper,
            @Value("${wrampath.mail.test-mode:true}") boolean testMode,
            @Value("${wrampath.resend.api-key:}") String resendApiKey,
            @Value("${wrampath.resend.from:onboarding@resend.dev}") String resendFrom,
            @Value("${wrampath.resend.test-recipient:}") String resendTestRecipient) {

        this.emailDraftRepository = emailDraftRepository;
        this.outreachHistoryRepository = outreachHistoryRepository;
        this.currentUserService = currentUserService;
        this.outreachService = outreachService;
        this.objectMapper = objectMapper;

        this.testMode = testMode;
        this.resendApiKey = resendApiKey;
        this.resendFrom = resendFrom;
        this.resendTestRecipient = resendTestRecipient;
    }

    public boolean isSmtpConfigured() {
        return resendApiKey != null && !resendApiKey.isBlank();
    }

    public boolean isTestModeEnforced() {
        return testMode;
    }

    /**
     * Sends password-reset emails through Resend.
     * In test mode, delivery is restricted to the configured
     * verified Resend account email.
     */
    public void sendPasswordResetEmail(
            String recipient,
            String subject,
            String body) {

        if (!isSmtpConfigured()) {
            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Resend email delivery is not configured"
            );
        }

        if (testMode && (
                resendTestRecipient == null
                || resendTestRecipient.isBlank()
                || !recipient.trim().equalsIgnoreCase(
                        resendTestRecipient.trim()
                ))) {

            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Password-reset email is restricted to the verified Resend test recipient"
            );
        }

        HttpURLConnection conn = null;

        try {
            Map<String, Object> payload = Map.of(
                    "from", resendFrom,
                    "to", List.of(recipient),
                    "subject", subject,
                    "text", body
            );

            conn = (HttpURLConnection) URI.create(
                    "https://api.resend.com/emails"
            ).toURL().openConnection();

            conn.setRequestMethod("POST");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(15000);

            conn.setRequestProperty(
                    "Authorization",
                    "Bearer " + resendApiKey
            );

            conn.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(objectMapper.writeValueAsBytes(payload));
            }

            int code = conn.getResponseCode();

            if (code < 200 || code >= 300) {
                InputStream errorStream = conn.getErrorStream();

                String errorBody = "";

                if (errorStream != null) {
                    try (InputStream is = errorStream) {
                        errorBody = new String(
                                is.readAllBytes(),
                                StandardCharsets.UTF_8
                        );
                    }
                }

                throw new IllegalStateException(
                        "Resend API HTTP " + code + ": " + errorBody
                );
            }

            log.info("Password-reset email accepted by Resend for {}",
                    recipient);

        } catch (Exception ex) {

            log.error(
                    "Password-reset email delivery failed: {}",
                    ex.getMessage()
            );

            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to send password-reset email"
            );

        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    @Transactional
    public OutreachResponse testSend(
            Long draftId,
            TestSendRequest request) {

        User user = currentUserService.getCurrentUser();

        EmailDraft draft = emailDraftRepository
                .findByIdAndUserId(draftId, user.getId())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Email draft not found: " + draftId
                ));

        if (!request.isConfirmed()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Explicit confirmation is required before sending a test email."
            );
        }

        String recipient = request.getRecipientEmail()
                .trim()
                .toLowerCase();

        String userEmail = user.getEmail()
                .trim()
                .toLowerCase();

        // STRICT SAFETY: Only send to the authenticated user's
        // own verified email address.
        if (!recipient.equals(userEmail) || !user.isEmailVerified()) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "Safety restriction: Test emails can only be sent to your own authenticated email ("
                            + user.getEmail()
                            + "). Sending to external or founder addresses is disabled."
            );
        }

        OutreachHistory record = new OutreachHistory();

        record.setUser(user);
        record.setFounder(draft.getFounder());
        record.setStartup(draft.getStartup());
        record.setEmailDraft(draft);
        record.setRecipientEmail(user.getEmail());
        record.setIntendedFounderEmail(
                draft.getFounder().getPublicEmail()
        );
        record.setSubject("[WRAMPATH TEST] " + draft.getSubject());
        record.setBodySnapshot(draft.getBody());
        record.setTestModeOnly(true);

        record.setNotes(
                request.getNotes() != null
                        ? request.getNotes()
                        : "Safe self-test email for "
                                + draft.getFounder().getFounderName()
        );

        if (!isSmtpConfigured()) {

            record.setStatus(OutreachStatus.FAILED);

            record.setErrorMessage(
                    "Resend API key (RESEND_API_KEY) is not configured. Draft preview remains saved."
            );

            OutreachHistory saved =
                    outreachHistoryRepository.save(record);

            return outreachService.toResponse(saved);
        }

        HttpURLConnection conn = null;

        try {

            String safeBody =
                    "--- WRAMPATH SAFE TEST EMAIL ---\n"
                    + "Intended Founder: "
                    + draft.getFounder().getFounderName()
                    + " (" + draft.getStartup().getName() + ")\n"
                    + "Test Mode: Active (delivered only to your own verified email)\n"
                    + "--------------------------------\n\n"
                    + draft.getBody();

            Map<String, Object> payload = Map.of(
                    "from", resendFrom,
                    "to", List.of(user.getEmail()),
                    "subject", "[WRAMPATH TEST] " + draft.getSubject(),
                    "text", safeBody
            );

            conn = (HttpURLConnection) URI.create(
                    "https://api.resend.com/emails"
            ).toURL().openConnection();

            conn.setRequestMethod("POST");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(15000);

            conn.setRequestProperty(
                    "Authorization",
                    "Bearer " + resendApiKey
            );

            conn.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(objectMapper.writeValueAsBytes(payload));
            }

            int code = conn.getResponseCode();

            InputStream responseStream =
                    code >= 200 && code < 300
                            ? conn.getInputStream()
                            : conn.getErrorStream();

            String responseBody = "";

            if (responseStream != null) {
                try (InputStream is = responseStream) {
                    responseBody = new String(
                            is.readAllBytes(),
                            StandardCharsets.UTF_8
                    );
                }
            }

            if (code < 200 || code >= 300) {
                throw new IllegalStateException(
                        "Resend API HTTP " + code + ": " + responseBody
                );
            }

            draft.setApproved(true);
            emailDraftRepository.save(draft);

            record.setStatus(OutreachStatus.SENT);
            record.setSentAt(LocalDateTime.now());
            record.setErrorMessage(null);

            log.info(
                    "Safe test email accepted by Resend for user {} for founder {}",
                    user.getEmail(),
                    draft.getFounder().getFounderName()
            );

        } catch (Exception ex) {

            log.warn(
                    "Resend test email failed for user {}: {}",
                    user.getEmail(),
                    ex.getMessage()
            );

            record.setStatus(OutreachStatus.FAILED);
            record.setErrorMessage(
                    "Resend delivery error: " + ex.getMessage()
            );

        } finally {

            if (conn != null) {
                conn.disconnect();
            }
        }

        OutreachHistory saved =
                outreachHistoryRepository.save(record);

        return outreachService.toResponse(saved);
    }
}
