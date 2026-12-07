package com.wrampath.dto;

import com.wrampath.entity.VerificationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public class FounderRequest {
    @NotNull(message = "Startup ID is required")
    private Long startupId;

    @NotBlank(message = "Founder name is required")
    private String founderName;

    @NotBlank(message = "Designation is required")
    private String designation;

    private String background;
    private String professionalExperience;
    private String linkedinUrl;
    private String publicEmail;
    private String emailSource;
    private VerificationStatus verificationStatus = VerificationStatus.UNAVAILABLE;
    private LocalDate verificationDate;

    @NotBlank(message = "Source URL is required")
    private String sourceUrl;

    private List<String> skills;

    public Long getStartupId() { return startupId; }
    public void setStartupId(Long startupId) { this.startupId = startupId; }
    public String getFounderName() { return founderName; }
    public void setFounderName(String founderName) { this.founderName = founderName; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public String getBackground() { return background; }
    public void setBackground(String background) { this.background = background; }
    public String getProfessionalExperience() { return professionalExperience; }
    public void setProfessionalExperience(String professionalExperience) { this.professionalExperience = professionalExperience; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }
    public String getPublicEmail() { return publicEmail; }
    public void setPublicEmail(String publicEmail) { this.publicEmail = publicEmail; }
    public String getEmailSource() { return emailSource; }
    public void setEmailSource(String emailSource) { this.emailSource = emailSource; }
    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
    public LocalDate getVerificationDate() { return verificationDate; }
    public void setVerificationDate(LocalDate verificationDate) { this.verificationDate = verificationDate; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
}
