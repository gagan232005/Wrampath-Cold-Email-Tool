package com.wrampath.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class OutreachResponse {
    private Long id;
    private Long founderId;
    private String founderName;
    private String founderDesignation;
    private Long startupId;
    private String startupName;
    private String startupIndustry;
    private Long emailDraftId;
    private String recipientEmail;
    private String intendedFounderEmail;
    private String subject;
    private String bodySnapshot;
    private String status;
    private boolean testModeOnly;
    private String errorMessage;
    private String notes;
    private LocalDate followUpDate;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getFounderId() { return founderId; }
    public void setFounderId(Long founderId) { this.founderId = founderId; }
    public String getFounderName() { return founderName; }
    public void setFounderName(String founderName) { this.founderName = founderName; }
    public String getFounderDesignation() { return founderDesignation; }
    public void setFounderDesignation(String founderDesignation) { this.founderDesignation = founderDesignation; }
    public Long getStartupId() { return startupId; }
    public void setStartupId(Long startupId) { this.startupId = startupId; }
    public String getStartupName() { return startupName; }
    public void setStartupName(String startupName) { this.startupName = startupName; }
    public String getStartupIndustry() { return startupIndustry; }
    public void setStartupIndustry(String startupIndustry) { this.startupIndustry = startupIndustry; }
    public Long getEmailDraftId() { return emailDraftId; }
    public void setEmailDraftId(Long emailDraftId) { this.emailDraftId = emailDraftId; }
    public String getRecipientEmail() { return recipientEmail; }
    public void setRecipientEmail(String recipientEmail) { this.recipientEmail = recipientEmail; }
    public String getIntendedFounderEmail() { return intendedFounderEmail; }
    public void setIntendedFounderEmail(String intendedFounderEmail) { this.intendedFounderEmail = intendedFounderEmail; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getBodySnapshot() { return bodySnapshot; }
    public void setBodySnapshot(String bodySnapshot) { this.bodySnapshot = bodySnapshot; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isTestModeOnly() { return testModeOnly; }
    public void setTestModeOnly(boolean testModeOnly) { this.testModeOnly = testModeOnly; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDate getFollowUpDate() { return followUpDate; }
    public void setFollowUpDate(LocalDate followUpDate) { this.followUpDate = followUpDate; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
