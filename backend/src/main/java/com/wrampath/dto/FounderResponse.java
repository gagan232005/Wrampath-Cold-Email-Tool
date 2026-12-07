package com.wrampath.dto;

import java.time.LocalDate;
import java.util.List;

public class FounderResponse {
    private Long id;
    private Long startupId;
    private String startupName;
    private String startupIndustry;
    private String startupLocation;
    private String startupWebsite;
    private String startupDescription;
    private String companyContactEmail;
    private String companyContactType;
    private String companyContactSource;
    private LocalDate companyContactVerifiedDate;
    private String founderName;
    private String designation;
    private String background;
    private String professionalExperience;
    private String linkedinUrl;
    private String publicEmail;
    private String emailSource;
    private String verificationStatus;
    private LocalDate verificationDate;
    private String sourceUrl;
    private List<String> skills;

    // Match context for the authenticated user (populated when available)
    private Double matchScore;
    private List<String> sharedSkills;
    private List<String> relevantProjects;
    private String industryConnection;
    private String matchReason;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStartupId() { return startupId; }
    public void setStartupId(Long startupId) { this.startupId = startupId; }
    public String getStartupName() { return startupName; }
    public void setStartupName(String startupName) { this.startupName = startupName; }
    public String getStartupIndustry() { return startupIndustry; }
    public void setStartupIndustry(String startupIndustry) { this.startupIndustry = startupIndustry; }
    public String getStartupLocation() { return startupLocation; }
    public void setStartupLocation(String startupLocation) { this.startupLocation = startupLocation; }
    public String getStartupWebsite() { return startupWebsite; }
    public void setStartupWebsite(String startupWebsite) { this.startupWebsite = startupWebsite; }
    public String getStartupDescription() { return startupDescription; }
    public void setStartupDescription(String startupDescription) { this.startupDescription = startupDescription; }
    public String getCompanyContactEmail() { return companyContactEmail; }
    public void setCompanyContactEmail(String companyContactEmail) { this.companyContactEmail = companyContactEmail; }
    public String getCompanyContactType() { return companyContactType; }
    public void setCompanyContactType(String companyContactType) { this.companyContactType = companyContactType; }
    public String getCompanyContactSource() { return companyContactSource; }
    public void setCompanyContactSource(String companyContactSource) { this.companyContactSource = companyContactSource; }
    public LocalDate getCompanyContactVerifiedDate() { return companyContactVerifiedDate; }
    public void setCompanyContactVerifiedDate(LocalDate companyContactVerifiedDate) { this.companyContactVerifiedDate = companyContactVerifiedDate; }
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
    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }
    public LocalDate getVerificationDate() { return verificationDate; }
    public void setVerificationDate(LocalDate verificationDate) { this.verificationDate = verificationDate; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
    public Double getMatchScore() { return matchScore; }
    public void setMatchScore(Double matchScore) { this.matchScore = matchScore; }
    public List<String> getSharedSkills() { return sharedSkills; }
    public void setSharedSkills(List<String> sharedSkills) { this.sharedSkills = sharedSkills; }
    public List<String> getRelevantProjects() { return relevantProjects; }
    public void setRelevantProjects(List<String> relevantProjects) { this.relevantProjects = relevantProjects; }
    public String getIndustryConnection() { return industryConnection; }
    public void setIndustryConnection(String industryConnection) { this.industryConnection = industryConnection; }
    public String getMatchReason() { return matchReason; }
    public void setMatchReason(String matchReason) { this.matchReason = matchReason; }
}
