package com.wrampath.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "startups", uniqueConstraints = {
        @UniqueConstraint(name = "uk_startups_name", columnNames = "name")
})
public class Startup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(nullable = false, length = 300)
    private String website;

    @Column(nullable = false, length = 100)
    private String industry;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 120)
    private String location;

    @Column(name = "founded_year")
    private Integer foundedYear;

    @Column(name = "employee_size", length = 60)
    private String employeeSize;

    @Column(name = "funding_stage", length = 80)
    private String fundingStage;

    @Column(name = "careers_page", length = 300)
    private String careersPage;

    @Column(name = "linkedin_url", length = 300)
    private String linkedinUrl;

    @Column(name = "company_contact_email", length = 190)
    private String companyContactEmail;

    @Column(name = "company_contact_type", length = 60)
    private String companyContactType;

    @Column(name = "company_contact_source", length = 350)
    private String companyContactSource;

    @Column(name = "company_contact_verified_date")
    private LocalDate companyContactVerifiedDate;

    @Column(name = "source_url", nullable = false, length = 350)
    private String sourceUrl;

    @Column(name = "last_verified_date", nullable = false)
    private LocalDate lastVerifiedDate;

    @OneToMany(mappedBy = "startup", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StartupTechnology> technologies = new ArrayList<>();

    @OneToMany(mappedBy = "startup", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Founder> founders = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.lastVerifiedDate == null) {
            this.lastVerifiedDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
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

    public List<StartupTechnology> getTechnologies() { return technologies; }
    public void setTechnologies(List<StartupTechnology> technologies) { this.technologies = technologies; }

    public List<Founder> getFounders() { return founders; }
    public void setFounders(List<Founder> founders) { this.founders = founders; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
