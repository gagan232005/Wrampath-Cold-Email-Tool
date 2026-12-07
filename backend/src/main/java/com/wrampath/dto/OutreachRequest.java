package com.wrampath.dto;

import com.wrampath.entity.OutreachStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class OutreachRequest {
    @NotNull(message = "Founder ID is required")
    private Long founderId;

    private Long emailDraftId;
    private String recipientEmail;
    private String subject;
    private String bodySnapshot;
    private OutreachStatus status = OutreachStatus.DRAFT;
    private String notes;
    private LocalDate followUpDate;

    public Long getFounderId() { return founderId; }
    public void setFounderId(Long founderId) { this.founderId = founderId; }
    public Long getEmailDraftId() { return emailDraftId; }
    public void setEmailDraftId(Long emailDraftId) { this.emailDraftId = emailDraftId; }
    public String getRecipientEmail() { return recipientEmail; }
    public void setRecipientEmail(String recipientEmail) { this.recipientEmail = recipientEmail; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getBodySnapshot() { return bodySnapshot; }
    public void setBodySnapshot(String bodySnapshot) { this.bodySnapshot = bodySnapshot; }
    public OutreachStatus getStatus() { return status; }
    public void setStatus(OutreachStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDate getFollowUpDate() { return followUpDate; }
    public void setFollowUpDate(LocalDate followUpDate) { this.followUpDate = followUpDate; }
}
