package com.wrampath.dto;

import java.time.LocalDateTime;

public class EmailDraftResponse {
    private Long id;
    private Long founderId;
    private String founderName;
    private String founderDesignation;
    private String founderPublicEmail;
    private String founderVerificationStatus;
    private Long startupId;
    private String startupName;
    private String startupIndustry;
    private String tone;
    private String subject;
    private String body;
    private String aiModelUsed;
    private String generationMode;
    private boolean approved;
    private int wordCount;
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
    public String getFounderPublicEmail() { return founderPublicEmail; }
    public void setFounderPublicEmail(String founderPublicEmail) { this.founderPublicEmail = founderPublicEmail; }
    public String getFounderVerificationStatus() { return founderVerificationStatus; }
    public void setFounderVerificationStatus(String founderVerificationStatus) { this.founderVerificationStatus = founderVerificationStatus; }
    public Long getStartupId() { return startupId; }
    public void setStartupId(Long startupId) { this.startupId = startupId; }
    public String getStartupName() { return startupName; }
    public void setStartupName(String startupName) { this.startupName = startupName; }
    public String getStartupIndustry() { return startupIndustry; }
    public void setStartupIndustry(String startupIndustry) { this.startupIndustry = startupIndustry; }
    public String getTone() { return tone; }
    public void setTone(String tone) { this.tone = tone; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public String getAiModelUsed() { return aiModelUsed; }
    public void setAiModelUsed(String aiModelUsed) { this.aiModelUsed = aiModelUsed; }
    public String getGenerationMode() { return generationMode; }
    public void setGenerationMode(String generationMode) { this.generationMode = generationMode; }
    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
    public int getWordCount() { return wordCount; }
    public void setWordCount(int wordCount) { this.wordCount = wordCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
