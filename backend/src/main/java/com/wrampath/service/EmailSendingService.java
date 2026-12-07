package com.wrampath.service;

import com.wrampath.dto.OutreachResponse;
import com.wrampath.dto.TestSendRequest;
import com.wrampath.entity.*;
import com.wrampath.exception.ApiException;
import com.wrampath.repository.EmailDraftRepository;
import com.wrampath.repository.OutreachHistoryRepository;
import com.wrampath.security.CurrentUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class EmailSendingService {

    private static final Logger log = LoggerFactory.getLogger(EmailSendingService.class);

    private final EmailDraftRepository emailDraftRepository;
    private final OutreachHistoryRepository outreachHistoryRepository;
    private final CurrentUserService currentUserService;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final OutreachService outreachService;

    private final boolean testMode;
    private final String mailUsername;
    private final String mailPassword;

    public EmailSendingService(EmailDraftRepository emailDraftRepository,
                               OutreachHistoryRepository outreachHistoryRepository,
                               CurrentUserService currentUserService,
                               ObjectProvider<JavaMailSender> mailSenderProvider,
                               OutreachService outreachService,
                               @Value("${wrampath.mail.test-mode:true}") boolean testMode,
                               @Value("${spring.mail.username:}") String mailUsername,
                               @Value("${spring.mail.password:}") String mailPassword) {
        this.emailDraftRepository = emailDraftRepository;
        this.outreachHistoryRepository = outreachHistoryRepository;
        this.currentUserService = currentUserService;
        this.mailSenderProvider = mailSenderProvider;
        this.outreachService = outreachService;
        this.testMode = testMode;
        this.mailUsername = mailUsername;
        this.mailPassword = mailPassword;
    }

    public boolean isSmtpConfigured() {
        return mailSenderProvider.getIfAvailable() != null
                && mailUsername != null && !mailUsername.isBlank()
                && mailPassword != null && !mailPassword.isBlank();
    }

    public boolean isTestModeEnforced() {
        return testMode;
    }

    @Transactional
    public OutreachResponse testSend(Long draftId, TestSendRequest request) {
        User user = currentUserService.getCurrentUser();
        EmailDraft draft = emailDraftRepository.findByIdAndUserId(draftId, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Email draft not found: " + draftId));

        if (!request.isConfirmed()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Explicit confirmation is required before sending a test email.");
        }

        String recipient = request.getRecipientEmail().trim().toLowerCase();
        String userEmail = user.getEmail().trim().toLowerCase();

        // STRICT ASSIGNMENT SAFETY: Never send to real founders; only allow user's own verified email.
        if (!recipient.equals(userEmail) || !user.isEmailVerified()) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "Safety restriction: Test emails can only be sent to your own authenticated email (" + user.getEmail() + "). Sending to external or founder addresses is disabled."
            );
        }

        OutreachHistory record = new OutreachHistory();
        record.setUser(user);
        record.setFounder(draft.getFounder());
        record.setStartup(draft.getStartup());
        record.setEmailDraft(draft);
        record.setRecipientEmail(user.getEmail());
        record.setIntendedFounderEmail(draft.getFounder().getPublicEmail());
        record.setSubject("[WRAMPATH TEST] " + draft.getSubject());
        record.setBodySnapshot(draft.getBody());
        record.setTestModeOnly(true);
        record.setNotes(request.getNotes() != null ? request.getNotes() : "Safe self-test email for " + draft.getFounder().getFounderName());

        if (!isSmtpConfigured()) {
            record.setStatus(OutreachStatus.FAILED);
            record.setErrorMessage("SMTP credentials (MAIL_USERNAME / MAIL_PASSWORD) are not configured. Draft preview remains saved.");
            OutreachHistory saved = outreachHistoryRepository.save(record);
            return outreachService.toResponse(saved);
        }

        try {
            JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(mailUsername);
            msg.setTo(user.getEmail());
            msg.setSubject("[WRAMPATH TEST] " + draft.getSubject());
            msg.setText(
                    "--- WRAMPATH SAFE TEST EMAIL ---\n" +
                    "Intended Founder: " + draft.getFounder().getFounderName() + " (" + draft.getStartup().getName() + ")\n" +
                    "Test Mode: Active (delivered only to your own verified email)\n" +
                    "--------------------------------\n\n" +
                    draft.getBody()
            );
            mailSender.send(msg);

            draft.setApproved(true);
            emailDraftRepository.save(draft);

            record.setStatus(OutreachStatus.SENT);
            record.setSentAt(LocalDateTime.now());
            record.setErrorMessage(null);
            log.info("Safe test email sent to user {} for founder {}", user.getEmail(), draft.getFounder().getFounderName());
        } catch (Exception ex) {
            log.warn("Test email SMTP send failed for user {}: {}", user.getEmail(), ex.getMessage());
            record.setStatus(OutreachStatus.FAILED);
            record.setErrorMessage("SMTP delivery error: " + ex.getMessage());
        }

        OutreachHistory saved = outreachHistoryRepository.save(record);
        return outreachService.toResponse(saved);
    }
}
