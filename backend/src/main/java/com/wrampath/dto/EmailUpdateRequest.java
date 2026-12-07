package com.wrampath.dto;

import com.wrampath.entity.EmailTone;
import jakarta.validation.constraints.NotBlank;

public class EmailUpdateRequest {
    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "Email body is required")
    private String body;

    private EmailTone tone;
    private Boolean approved;

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public EmailTone getTone() { return tone; }
    public void setTone(EmailTone tone) { this.tone = tone; }
    public Boolean getApproved() { return approved; }
    public void setApproved(Boolean approved) { this.approved = approved; }
}
