package com.wrampath.dto;

import com.wrampath.entity.EmailTone;

public class EmailGenerateRequest {
    private EmailTone tone = EmailTone.PROFESSIONAL;
    private String customFocus;

    public EmailTone getTone() { return tone; }
    public void setTone(EmailTone tone) { this.tone = tone; }
    public String getCustomFocus() { return customFocus; }
    public void setCustomFocus(String customFocus) { this.customFocus = customFocus; }
}
