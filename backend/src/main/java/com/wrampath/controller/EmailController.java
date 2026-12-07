package com.wrampath.controller;

import com.wrampath.dto.*;
import com.wrampath.service.EmailGenerationService;
import com.wrampath.service.EmailSendingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/emails")
@Tag(name = "Emails", description = "AI email generation, draft editing, and safe test-send")
public class EmailController {

    private final EmailGenerationService emailGenerationService;
    private final EmailSendingService emailSendingService;

    public EmailController(EmailGenerationService emailGenerationService,
                           EmailSendingService emailSendingService) {
        this.emailGenerationService = emailGenerationService;
        this.emailSendingService = emailSendingService;
    }

    @PostMapping("/generate/{founderId}")
    @Operation(summary = "Generate a personalized cold email draft for a founder")
    public ResponseEntity<EmailDraftResponse> generateEmail(
            @PathVariable Long founderId,
            @RequestBody(required = false) EmailGenerateRequest request) {
        return ResponseEntity.ok(emailGenerationService.generateForFounder(founderId, request));
    }

    @GetMapping
    @Operation(summary = "List all email drafts for the authenticated user")
    public ResponseEntity<List<EmailDraftResponse>> listDrafts() {
        return ResponseEntity.ok(emailGenerationService.listDrafts());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an email draft by ID")
    public ResponseEntity<EmailDraftResponse> getDraft(@PathVariable Long id) {
        return ResponseEntity.ok(emailGenerationService.getDraft(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edit and/or approve an email draft")
    public ResponseEntity<EmailDraftResponse> updateDraft(
            @PathVariable Long id,
            @Valid @RequestBody EmailUpdateRequest request) {
        return ResponseEntity.ok(emailGenerationService.updateDraft(id, request));
    }

    @PostMapping("/{id}/regenerate")
    @Operation(summary = "Regenerate an existing email draft with selected tone")
    public ResponseEntity<EmailDraftResponse> regenerateDraft(
            @PathVariable Long id,
            @RequestBody(required = false) EmailGenerateRequest request) {
        return ResponseEntity.ok(emailGenerationService.regenerateDraft(id, request));
    }

    @PostMapping("/{id}/test-send")
    @Operation(summary = "Safely send a test email ONLY to the authenticated user's own email")
    public ResponseEntity<OutreachResponse> testSend(
            @PathVariable Long id,
            @Valid @RequestBody TestSendRequest request) {
        return ResponseEntity.ok(emailSendingService.testSend(id, request));
    }
}
