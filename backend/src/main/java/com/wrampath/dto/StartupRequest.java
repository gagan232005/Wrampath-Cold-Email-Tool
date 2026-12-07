package com.wrampath.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;

public class StartupRequest {
    @NotBlank(message = "Startup name is required")
    private String name;

    @NotBlank(message = "Website URL is required")
    private String website;

    @NotBlank(message = "Industry is required")
    private String industry;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Location is required")
    private String location;

    private Integer foundedYear;
    private String employeeSize;
    private String fundingStage;
    private String careersPage;
    private String linkedinUrl;

    @NotBlank(message = "Source URL is required")
    private String sourceUrl;

    private LocalDate lastVerifiedDate;
    private List<String> technologies;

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
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
    public LocalDate getLastVerifiedDate() { return lastVerifiedDate; }
    public void setLastVerifiedDate(LocalDate lastVerifiedDate) { this.lastVerifiedDate = lastVerifiedDate; }
    public List<String> getTechnologies() { return technologies; }
    public void setTechnologies(List<String> technologies) { this.technologies = technologies; }
}
