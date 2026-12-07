package com.wrampath.dto;

import java.time.LocalDate;
import java.util.List;

public class StartupResponse {
    private Long id;
    private String name;
    private String website;
    private String industry;
    private String description;
    private String location;
    private Integer foundedYear;
    private String employeeSize;
    private String fundingStage;
    private String careersPage;
    private String linkedinUrl;
    private String companyContactEmail;
    private String companyContactType;
    private String companyContactSource;
    private LocalDate companyContactVerifiedDate;
    private String sourceUrl;
    private LocalDate lastVerifiedDate;
    private List<String> technologies;
    private List<FounderSummary> founders;
    private Double matchPercentage;
    private String matchReason;

    public static class FounderSummary {
        private Long id;
        private String founderName;
        private String designation;
        private String verificationStatus;
        private String publicEmail;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getFounderName() { return founderName; }
        public void setFounderName(String founderName) { this.founderName = founderName; }
        public String getDesignation() { return designation; }
        public void setDesignation(String designation) { this.designation = designation; }
        public String getVerificationStatus() { return verificationStatus; }
        public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }
        public String getPublicEmail() { return publicEmail; }
        public void setPublicEmail(String publicEmail) { this.publicEmail = publicEmail; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Integer getFoundedYear() { return foundedYear; }
    public void setFoundedYear(Integer foundedYear) { this.foundedYear = foundedYear; }
    public String getEmployeeSize() { return employeeSize; }
    public void setEmployeeSize(String employeeSize) { this.employeeSize = employeeSize; }
    public String getFundingStage() { return fundingStage; }
    public void setFundingStage(String fundingStage) { this.fundingStage = fundingStage; }
    public String getCareersPage() { return careersPage; }
    public void setCareersPage(String careersPage) { this.careersPage = careersPage; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }
    public String getCompanyContactEmail() { return companyContactEmail; }
    public void setCompanyContactEmail(String companyContactEmail) { this.companyContactEmail = companyContactEmail; }
    public String getCompanyContactType() { return companyContactType; }
    public void setCompanyContactType(String companyContactType) { this.companyContactType = companyContactType; }
    public String getCompanyContactSource() { return companyContactSource; }
    public void setCompanyContactSource(String companyContactSource) { this.companyContactSource = companyContactSource; }
    public LocalDate getCompanyContactVerifiedDate() { return companyContactVerifiedDate; }
    public void setCompanyContactVerifiedDate(LocalDate companyContactVerifiedDate) { this.companyContactVerifiedDate = companyContactVerifiedDate; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
    public LocalDate getLastVerifiedDate() { return lastVerifiedDate; }
    public void setLastVerifiedDate(LocalDate lastVerifiedDate) { this.lastVerifiedDate = lastVerifiedDate; }
    public List<String> getTechnologies() { return technologies; }
    public void setTechnologies(List<String> technologies) { this.technologies = technologies; }
    public List<FounderSummary> getFounders() { return founders; }
    public void setFounders(List<FounderSummary> founders) { this.founders = founders; }
    public Double getMatchPercentage() { return matchPercentage; }
    public void setMatchPercentage(Double matchPercentage) { this.matchPercentage = matchPercentage; }
    public String getMatchReason() { return matchReason; }
    public void setMatchReason(String matchReason) { this.matchReason = matchReason; }
}
